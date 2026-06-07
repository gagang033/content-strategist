package com.contentstrategist.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.contentstrategist.application.dto.ContentIdeaRequest;
import com.contentstrategist.domain.model.ContentType;
import org.junit.jupiter.api.Test;

class ContentIdeaServiceTest {

    @Test
    void returnsFiveFallbackIdeas() {
        var service = new ContentIdeaService(new FallbackContentIdeaGenerator());
        var response = service.generateIdeas(new ContentIdeaRequest(
                ContentType.REEL,
                "Restarting after a long content break",
                "Build trust and reintroduce myself"
        ));

        assertThat(response.ideas()).hasSize(5);
        assertThat(response.ideas().getFirst().hook()).contains("100k");
    }
}
