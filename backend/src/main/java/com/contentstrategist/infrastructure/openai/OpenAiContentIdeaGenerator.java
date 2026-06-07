package com.contentstrategist.infrastructure.openai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.contentstrategist.application.dto.ContentIdeaRequest;
import com.contentstrategist.application.dto.ContentIdeaResponse;
import com.contentstrategist.application.service.ContentIdeaGenerator;
import com.contentstrategist.application.service.PromptFactory;
import com.contentstrategist.domain.model.ContentIdea;
import java.util.List;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnExpression("'${app.openai.api-key:}' != ''")
public class OpenAiContentIdeaGenerator implements ContentIdeaGenerator {

    private final RestClient restClient;
    private final OpenAiProperties properties;
    private final PromptFactory promptFactory;
    private final ObjectMapper objectMapper;

    public OpenAiContentIdeaGenerator(
            RestClient openAiRestClient,
            OpenAiProperties properties,
            PromptFactory promptFactory,
            ObjectMapper objectMapper
    ) {
        this.restClient = openAiRestClient;
        this.properties = properties;
        this.promptFactory = promptFactory;
        this.objectMapper = objectMapper;
    }

    @Override
    public ContentIdeaResponse generate(ContentIdeaRequest request) {
        var response = restClient.post()
                .uri("/responses")
                .body(buildRequest(request))
                .retrieve()
                .body(OpenAiResponse.class);

        if (response == null) {
            throw new IllegalStateException("OpenAI returned an empty response");
        }
        return parseStructuredOutput(response);
    }

    private Map<String, Object> buildRequest(ContentIdeaRequest request) {
        return Map.of(
                "model", properties.model(),
                "input", List.of(Map.of(
                        "role", "user",
                        "content", List.of(Map.of(
                                "type", "input_text",
                                "text", promptFactory.buildContentIdeasPrompt(request)
                        ))
                )),
                "text", Map.of(
                        "format", Map.of(
                                "type", "json_schema",
                                "name", "content_ideas_response",
                                "strict", true,
                                "schema", contentIdeasSchema()
                        )
                )
        );
    }

    private Map<String, Object> contentIdeasSchema() {
        var ideaProperties = Map.of(
                "title", Map.of("type", "string"),
                "hook", Map.of("type", "string"),
                "scriptOutline", Map.of("type", "string"),
                "caption", Map.of("type", "string"),
                "cta", Map.of("type", "string")
        );
        var ideaSchema = Map.of(
                "type", "object",
                "additionalProperties", false,
                "required", List.of("title", "hook", "scriptOutline", "caption", "cta"),
                "properties", ideaProperties
        );
        return Map.of(
                "type", "object",
                "additionalProperties", false,
                "required", List.of("ideas"),
                "properties", Map.of(
                        "ideas", Map.of(
                                "type", "array",
                                "minItems", 5,
                                "maxItems", 5,
                                "items", ideaSchema
                        )
                )
        );
    }

    private ContentIdeaResponse parseStructuredOutput(OpenAiResponse response) {
        return response.output().stream()
                .filter(item -> "message".equals(item.type()))
                .flatMap(item -> item.content().stream())
                .filter(content -> "output_text".equals(content.type()))
                .map(OpenAiContent::text)
                .findFirst()
                .map(this::readJson)
                .orElseThrow(() -> new IllegalStateException("OpenAI response did not include output_text"));
    }

    private ContentIdeaResponse readJson(String text) {
        try {
            var root = objectMapper.readValue(text, JsonNode.class);
            var ideas = objectMapper.convertValue(root.get("ideas"), new TypeReference<List<ContentIdea>>() {});
            return new ContentIdeaResponse(ideas);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not parse OpenAI structured output", exception);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OpenAiResponse(List<OpenAiOutput> output) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OpenAiOutput(String type, List<OpenAiContent> content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record OpenAiContent(String type, String text) {
    }
}
