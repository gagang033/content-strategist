package com.contentstrategist.interfaces.rest;

import com.contentstrategist.application.dto.ContentIdeaRequest;
import com.contentstrategist.application.dto.ContentIdeaResponse;
import com.contentstrategist.application.service.ContentIdeaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/content-ideas")
public class ContentIdeaController {

    private final ContentIdeaService contentIdeaService;

    public ContentIdeaController(ContentIdeaService contentIdeaService) {
        this.contentIdeaService = contentIdeaService;
    }

    @PostMapping
    ResponseEntity<ContentIdeaResponse> createContentIdeas(@Valid @RequestBody ContentIdeaRequest request) {
        return ResponseEntity.ok(contentIdeaService.generateIdeas(request));
    }
}
