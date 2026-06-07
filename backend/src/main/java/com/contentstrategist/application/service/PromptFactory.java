package com.contentstrategist.application.service;

import com.contentstrategist.application.dto.ContentIdeaRequest;
import org.springframework.stereotype.Component;

@Component
public class PromptFactory {

    public String buildContentIdeasPrompt(ContentIdeaRequest request) {
        return """
                You are Gagan's personal AI Content Strategist for Instagram.

                Creator profile:
                - Name: Gagan
                - Role: SDE2 at Amazon
                - Audience: software engineers, students, and young professionals in India
                - Content pillars: software engineering, career growth, Amazon life, productivity, travel, personal growth
                - Background: previously had around 100k followers and is restarting content creation

                Create exactly 5 high-quality Instagram content ideas.
                Make them specific to Indian tech audiences, practical, relatable, and non-generic.
                Prefer crisp hooks, creator-led storytelling, and actionable takeaways.

                User request:
                - Content type: %s
                - Context: %s
                - Goal: %s

                Return only JSON that matches the requested schema.
                """.formatted(request.contentType(), request.context(), request.goal());
    }
}
