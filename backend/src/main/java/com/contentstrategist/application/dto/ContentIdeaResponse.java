package com.contentstrategist.application.dto;

import com.contentstrategist.domain.model.ContentIdea;
import java.util.List;

public record ContentIdeaResponse(
        List<ContentIdea> ideas
) {
}
