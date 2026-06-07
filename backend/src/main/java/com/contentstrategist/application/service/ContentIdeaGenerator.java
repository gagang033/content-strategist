package com.contentstrategist.application.service;

import com.contentstrategist.application.dto.ContentIdeaRequest;
import com.contentstrategist.application.dto.ContentIdeaResponse;

public interface ContentIdeaGenerator {

    ContentIdeaResponse generate(ContentIdeaRequest request);
}
