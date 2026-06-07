package com.contentstrategist.application.service;

import com.contentstrategist.application.dto.ContentIdeaRequest;
import com.contentstrategist.application.dto.ContentIdeaResponse;
import com.contentstrategist.domain.model.ContentIdea;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FallbackContentIdeaGenerator implements ContentIdeaGenerator {

    @Override
    public ContentIdeaResponse generate(ContentIdeaRequest request) {
        var contentType = request.contentType().name().toLowerCase();
        var ideas = List.of(
                idea("The restart story",
                        "I had 100k followers. Then I stopped. Here is why I am starting again.",
                        "1. Open with the restart. 2. Share what changed. 3. Explain the new content direction. 4. Invite the audience to grow with you.",
                        "Restarting my creator journey with clearer intent: engineering, career growth, Amazon life, productivity, travel, and personal growth. This time, we build in public.",
                        "Comment RESTART if you are rebuilding something too."),
                idea("Amazon SDE2 lesson",
                        "One career lesson I learned at Amazon that college never taught me.",
                        "1. Set up a real workplace moment. 2. Explain the lesson. 3. Show how students and engineers can apply it. 4. End with a small action.",
                        "The biggest career accelerators are rarely just coding skills. Communication, ownership, and judgment compound fast.",
                        "Save this before your next internship or project review."),
                idea("India tech career myth",
                        "A myth Indian software engineers need to stop believing.",
                        "1. Name the myth. 2. Explain why it is tempting. 3. Share your take from experience. 4. Give a practical replacement mindset.",
                        "Your career is not only your tech stack. It is also your taste in problems, your consistency, and your ability to make teams trust your work.",
                        "Share this with a friend preparing for tech interviews."),
                idea("Productivity system for engineers",
                        "My simple productivity setup as an SDE2 and creator.",
                        "1. Show the problem of context switching. 2. Share your weekly system. 3. Mention one tool or ritual. 4. Explain the result.",
                        "A productivity system should reduce decisions, not create a second job. Keep it boring enough to repeat.",
                        "Comment SYSTEM and I will share the template in a future %s.".formatted(contentType)),
                idea("Travel and personal growth angle",
                        "Travel taught me one thing debugging never could.",
                        "1. Start with a travel moment. 2. Connect it to uncertainty. 3. Relate it to engineering and growth. 4. Close with reflection.",
                        "The best engineers I know are comfortable being beginners. Travel keeps reminding me how valuable that skill is.",
                        "Follow for engineering lessons with a little more life in them.")
        );
        return new ContentIdeaResponse(ideas);
    }

    private ContentIdea idea(String title, String hook, String outline, String caption, String cta) {
        return new ContentIdea(title, hook, outline, caption, cta);
    }
}
