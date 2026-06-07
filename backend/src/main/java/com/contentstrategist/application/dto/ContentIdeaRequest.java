package com.contentstrategist.application.dto;

import com.contentstrategist.domain.model.ContentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ContentIdeaRequest(
        @NotNull ContentType contentType,
        @NotBlank @Size(max = 2000) String context,
        @NotBlank @Size(max = 500) String goal
) {
}
