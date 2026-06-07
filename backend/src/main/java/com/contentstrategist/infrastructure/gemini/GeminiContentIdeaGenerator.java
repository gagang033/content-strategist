package com.contentstrategist.infrastructure.gemini;

import com.contentstrategist.application.dto.ContentIdeaRequest;
import com.contentstrategist.application.dto.ContentIdeaResponse;
import com.contentstrategist.application.service.ContentIdeaGenerator;
import com.contentstrategist.application.service.PromptFactory;
import com.contentstrategist.domain.model.ContentIdea;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnExpression("'${app.gemini.api-key:}' != ''")
public class GeminiContentIdeaGenerator implements ContentIdeaGenerator {

    private static final Logger logger = LoggerFactory.getLogger(GeminiContentIdeaGenerator.class);

    private final GeminiProperties properties;
    private final PromptFactory promptFactory;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public GeminiContentIdeaGenerator(
            GeminiProperties properties,
            PromptFactory promptFactory,
            ObjectMapper objectMapper
    ) {
        this.properties = properties;
        this.promptFactory = promptFactory;
        this.objectMapper = objectMapper;
        
        var requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(properties.timeoutSeconds()));
        
        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta/models")
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public ContentIdeaResponse generate(ContentIdeaRequest request) {
        try {
            logger.info("Generating ideas with Gemini: contentType={}, model={}", request.contentType(), properties.model());
            var prompt = promptFactory.buildContentIdeasPrompt(request);
            var enhancedPrompt = prompt + "\n\nRespond with ONLY a valid JSON object. No markdown, no comments. JSON format: {\"ideas\": [{\"title\": \"...\", \"hook\": \"...\", \"scriptOutline\": \"...\", \"caption\": \"...\", \"cta\": \"...\"}]}";
            
            var requestBody = Map.of(
                    "contents", List.of(Map.of(
                            "parts", List.of(Map.of(
                                    "text", enhancedPrompt
                            ))
                    )),
                    "generationConfig", Map.of(
                            "temperature", 1.0,
                            "topK", 40,
                            "topP", 0.95,
                            "maxOutputTokens", 4096
                    ),
                    "systemInstruction", Map.of(
                            "parts", List.of(Map.of(
                                    "text", "You are a content strategist. Return ONLY valid JSON with no additional text or markdown. The JSON must be complete and valid."
                            ))
                    )
            );
            
            var uri = "/" + properties.model() + ":generateContent?key=" + properties.apiKey();
            logger.debug("Calling Gemini API at: https://generativelanguage.googleapis.com/v1beta/models{}", uri.replace(properties.apiKey(), "***"));
            
            var rawResponse = restClient.post()
                    .uri(uri)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);
            
            logger.info("Raw Gemini API response: {}", rawResponse);
            
            var response = objectMapper.readValue(rawResponse, GeminiResponse.class);
            
            if (response == null || response.candidates().isEmpty()) {
                throw new IllegalStateException("Gemini returned no candidates");
            }
            
            var candidate = response.candidates().get(0);
            if (candidate.content().parts().isEmpty()) {
                throw new IllegalStateException("Gemini response contains no parts");
            }
            
            var textContent = candidate.content().parts().get(0).text();
            logger.info("Raw Gemini text content (first 1000 chars): {}", textContent.substring(0, Math.min(1000, textContent.length())));
            
            // The text field contains a JSON string, possibly escaped
            // Try to parse it directly, then extract JSON if needed
            var jsonText = textContent;
            
            // If it starts with a quote, it's been escaped - unescape it
            if (jsonText.startsWith("\"") && jsonText.endsWith("\"")) {
                jsonText = jsonText.substring(1, jsonText.length() - 1);
                // Unescape JSON
                jsonText = jsonText.replace("\\\"", "\"").replace("\\\\", "\\");
            }
            
            // Find the first { and last } to extract valid JSON
            var firstBrace = jsonText.indexOf('{');
            var lastBrace = jsonText.lastIndexOf('}');
            if (firstBrace >= 0 && lastBrace > firstBrace) {
                jsonText = jsonText.substring(firstBrace, lastBrace + 1);
            }
            
            logger.info("Extracted JSON (first 1000 chars): {}", jsonText.substring(0, Math.min(1000, jsonText.length())));
            return parseStructuredOutput(jsonText);
        } catch (Exception exception) {
            var url = "https://generativelanguage.googleapis.com/v1beta/models/" + properties.model() + ":generateContent?key=***";
            logger.error("Gemini API call failed. URL: {}, Model: {}, Error: {}", url, properties.model(), exception.getMessage(), exception);
            throw new IllegalStateException("Could not generate ideas with Gemini: " + exception.getMessage(), exception);
        }
    }


    private ContentIdeaResponse parseStructuredOutput(String text) {
        try {
            logger.debug("Parsing Gemini response: {}", text);
            var root = objectMapper.readValue(text, JsonNode.class);
            var ideas = objectMapper.convertValue(root.get("ideas"), new TypeReference<List<ContentIdea>>() {});
            return new ContentIdeaResponse(ideas);
        } catch (Exception exception) {
            logger.error("Failed to parse Gemini response. Raw text: {}, Error: {}", text, exception.getMessage(), exception);
            throw new IllegalStateException("Could not parse Gemini structured output: " + exception.getMessage(), exception);
        }
    }

    private record GeminiResponse(List<Candidate> candidates) {}
    
    private record Candidate(Content content) {}
    
    private record Content(List<Part> parts) {}
    
    private record Part(String text) {}
}

