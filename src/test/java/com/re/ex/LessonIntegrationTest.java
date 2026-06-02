package com.re.ex;

import com.re.ex.entity.Course;
import com.re.ex.entity.LessonVideo;
import com.re.ex.entity.Purchase;
import com.re.ex.repository.CourseRepository;
import com.re.ex.repository.LessonVideoRepository;
import com.re.ex.repository.PurchaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class LessonIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonVideoRepository lessonVideoRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    private Long freeVideoId;
    private Long premiumVideoId;

    @BeforeEach
    public void setup() {
        purchaseRepository.deleteAll();
        lessonVideoRepository.deleteAll();
        courseRepository.deleteAll();

        Course course = courseRepository.save(new Course(null, "Test Spring Course"));

        LessonVideo freeVideo = lessonVideoRepository.save(new LessonVideo(null, course.getId(), "https://example.com/free", true));
        freeVideoId = freeVideo.getId();

        LessonVideo premiumVideo = lessonVideoRepository.save(new LessonVideo(null, course.getId(), "https://example.com/premium", false));
        premiumVideoId = premiumVideo.getId();

        purchaseRepository.save(new Purchase(null, "studentA", course.getId()));
    }

    @Test
    public void testWatchFreeLesson_Success() throws Exception {
        mockMvc.perform(get("/api/lessons/watch")
                        .param("lessonId", String.valueOf(freeVideoId))
                        .header("X-User", "studentB"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.videoUrl", is("https://example.com/free")));
    }

    @Test
    public void testWatchPremiumLesson_WithPurchase_Success() throws Exception {
        mockMvc.perform(get("/api/lessons/watch")
                        .param("lessonId", String.valueOf(premiumVideoId))
                        .header("X-User", "studentA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.videoUrl", is("https://example.com/premium")));
    }

    @Test
    public void testWatchPremiumLesson_WithoutPurchase_Forbidden() throws Exception {
        mockMvc.perform(get("/api/lessons/watch")
                        .param("lessonId", String.valueOf(premiumVideoId))
                        .header("X-User", "studentB"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", is("You have not purchased this course yet.")))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    public void testWatchPremiumLesson_NoUserHeader_Forbidden() throws Exception {
        mockMvc.perform(get("/api/lessons/watch")
                        .param("lessonId", String.valueOf(premiumVideoId)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", is("You have not purchased this course yet.")))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    public void testWatchNonExistentLesson_NotFound() throws Exception {
        long nonExistentId = 9999L;
        mockMvc.perform(get("/api/lessons/watch")
                        .param("lessonId", String.valueOf(nonExistentId))
                        .header("X-User", "studentA"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", is("Video not found with ID: " + nonExistentId)))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    public void testWatchLesson_InvalidNegativeId_BadRequest() throws Exception {
        mockMvc.perform(get("/api/lessons/watch")
                        .param("lessonId", "-5")
                        .header("X-User", "studentA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("must be greater than or equal to 1")))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    public void testWatchLesson_InvalidZeroId_BadRequest() throws Exception {
        mockMvc.perform(get("/api/lessons/watch")
                        .param("lessonId", "0")
                        .header("X-User", "studentA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("must be greater than or equal to 1")))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }
}
