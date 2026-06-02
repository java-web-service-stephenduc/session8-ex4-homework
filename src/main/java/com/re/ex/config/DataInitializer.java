package com.re.ex.config;

import com.re.ex.entity.Course;
import com.re.ex.entity.LessonVideo;
import com.re.ex.entity.Purchase;
import com.re.ex.repository.CourseRepository;
import com.re.ex.repository.LessonVideoRepository;
import com.re.ex.repository.PurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LessonVideoRepository lessonVideoRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Override
    public void run(String... args) throws Exception {
        if (courseRepository.count() == 0) {
            // Seed Courses
            Course course1 = courseRepository.save(new Course(null, "Spring Boot AOP Mastery"));
            Course course2 = courseRepository.save(new Course(null, "Java Web Service Advanced"));

            // Seed LessonVideos
            // Free video on Course 1
            lessonVideoRepository.save(new LessonVideo(null, course1.getId(), "https://example.com/aop-intro", true));
            // Premium video on Course 1
            lessonVideoRepository.save(new LessonVideo(null, course1.getId(), "https://example.com/aop-advanced-pointcuts", false));
            // Premium video on Course 2
            lessonVideoRepository.save(new LessonVideo(null, course2.getId(), "https://example.com/ws-rest-security", false));

            // Seed Purchases
            // User 'alice' purchased Course 1
            purchaseRepository.save(new Purchase(null, "alice", course1.getId()));
            // User 'bob' purchased Course 2
            purchaseRepository.save(new Purchase(null, "bob", course2.getId()));

            System.out.println("========== [SEED] Database seeded successfully ==========");
        }
    }
}
