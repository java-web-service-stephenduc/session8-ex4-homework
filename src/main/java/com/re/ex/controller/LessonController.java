package com.re.ex.controller;

import com.re.ex.service.LessonService;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/lessons")
@Validated
public class LessonController {

    @Autowired
    private LessonService lessonService;

    @GetMapping("/watch")
    public ResponseEntity<Map<String, String>> watchLesson(
            @RequestHeader(value = "X-User", required = false) String username,
            @RequestParam("lessonId") @Min(value = 1, message = "Lesson ID must be greater than or equal to 1") Long lessonId) {

        String videoUrl = lessonService.watchLesson(lessonId, username);

        Map<String, String> response = new HashMap<>();
        response.put("videoUrl", videoUrl);
        return ResponseEntity.ok(response);
    }
}
