package com.contentstrategist.application.service;

import com.contentstrategist.application.dto.ContentIdeaRequest;
import com.contentstrategist.application.dto.ContentIdeaResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ContentIdeaService {

    private final ContentIdeaGeneratorFactory generatorFactory;
    private final ContentIdeaGenerator generator;

    @Autowired
    public ContentIdeaService(ContentIdeaGeneratorFactory generatorFactory) {
        this.generatorFactory = generatorFactory;
        this.generator = null;
    }

    ContentIdeaService(ContentIdeaGenerator generator) {
        this.generatorFactory = null;
        this.generator = generator;
    }

    public ContentIdeaResponse generateIdeas(ContentIdeaRequest request) {
        if (generator != null) {
            return generator.generate(request);
        }
        return generatorFactory.getGenerator().generate(request);
    }
}
