package com.contentstrategist.application.service;

import com.contentstrategist.application.dto.ContentIdeaRequest;
import com.contentstrategist.application.dto.ContentIdeaResponse;
import org.springframework.stereotype.Service;

@Service
public class ContentIdeaService {

    private final ContentIdeaGeneratorFactory generatorFactory;

    public ContentIdeaService(ContentIdeaGeneratorFactory generatorFactory) {
        this.generatorFactory = generatorFactory;
    }

    public ContentIdeaResponse generateIdeas(ContentIdeaRequest request) {
        return generatorFactory.getGenerator().generate(request);
    }
}
