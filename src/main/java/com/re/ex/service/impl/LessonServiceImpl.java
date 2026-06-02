package com.re.ex.service.impl;

import com.re.ex.entity.LessonVideo;
import com.re.ex.exception.AccessDeniedException;
import com.re.ex.exception.ResourceNotFoundException;
import com.re.ex.repository.LessonVideoRepository;
import com.re.ex.repository.PurchaseRepository;
import com.re.ex.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LessonServiceImpl implements LessonService {

    @Autowired
    private LessonVideoRepository lessonVideoRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Override
    public String watchLesson(Long lessonId, String username) {
        LessonVideo video = lessonVideoRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with ID: " + lessonId));

        // If the video is not free, verify course purchase
        if (video.getIsFree() == null || !video.getIsFree()) {
            if (username == null || username.trim().isEmpty()) {
                throw new AccessDeniedException("You have not purchased this course yet.");
            }
            boolean purchased = purchaseRepository.existsByUsernameAndCourseId(username, video.getCourseId());
            if (!purchased) {
                throw new AccessDeniedException("You have not purchased this course yet.");
            }
        }

        return video.getVideoUrl();
    }
}
