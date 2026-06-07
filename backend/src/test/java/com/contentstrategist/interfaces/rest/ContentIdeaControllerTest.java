package com.contentstrategist.interfaces.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.contentstrategist.application.service.ContentIdeaGeneratorFactory;
import com.contentstrategist.application.service.ContentIdeaService;
import com.contentstrategist.application.service.FallbackContentIdeaGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContentIdeaController.class)
@Import({ContentIdeaService.class, FallbackContentIdeaGenerator.class, ContentIdeaGeneratorFactory.class, ApiExceptionHandler.class, CorsConfiguration.class})
class ContentIdeaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsContentIdeas() throws Exception {
        mockMvc.perform(post("/content-ideas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "contentType": "reel",
                                  "context": "Restarting Instagram after a break",
                                  "goal": "Reintroduce myself to Indian software engineers"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ideas", hasSize(5)))
                .andExpect(jsonPath("$.ideas[0].hook").exists())
                .andExpect(jsonPath("$.ideas[0].caption").exists())
                .andExpect(jsonPath("$.ideas[0].cta").exists());
    }
}
