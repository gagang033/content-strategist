package com.contentstrategist.application.service;

import com.contentstrategist.infrastructure.gemini.GeminiContentIdeaGenerator;
import com.contentstrategist.infrastructure.openai.OpenAiContentIdeaGenerator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class ContentIdeaGeneratorFactory {

    private final GeminiContentIdeaGenerator geminiContentIdeaGenerator;
    private final OpenAiContentIdeaGenerator openAiContentIdeaGenerator;
    private final ContentIdeaGenerator fallbackGenerator;

    public ContentIdeaGeneratorFactory(
            ObjectProvider<GeminiContentIdeaGenerator> geminiContentIdeaGenerator,
            ObjectProvider<OpenAiContentIdeaGenerator> openAiContentIdeaGenerator,
            FallbackContentIdeaGenerator fallbackGenerator
    ) {
        this.geminiContentIdeaGenerator = geminiContentIdeaGenerator.getIfAvailable();
        this.openAiContentIdeaGenerator = openAiContentIdeaGenerator.getIfAvailable();
        this.fallbackGenerator = fallbackGenerator;
    }

    public ContentIdeaGenerator getGenerator() {
        if (geminiContentIdeaGenerator != null) {
            return geminiContentIdeaGenerator;
        }
        if (openAiContentIdeaGenerator != null) {
            return openAiContentIdeaGenerator;
        }
        return fallbackGenerator;
    }
}
