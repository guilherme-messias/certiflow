package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.ToggleCourseActiveRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.exceptions.CourseNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class ToggleCourseActive {
    @Autowired
    private CourseRepository courseRepository;

    @Transactional
    public CourseEntity execute(ToggleCourseActiveRequestDTO toggleCourseActiveRequestDTO, UUID courseId) {
        log.debug("Toggling course active status for course with ID: {}", courseId);

        CourseEntity course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.debug("Course with ID: {} not found", courseId);
                    return new CourseNotFoundException("Course not found");
                });

        course.setActive(toggleCourseActiveRequestDTO.isActive());

        log.debug("Course active status toggled successfully for course with ID: {}", courseId);
        return courseRepository.save(course);
    }
}
