package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class DeleteCourse {
    @Autowired
    private CourseRepository courseRepository;

    @Transactional
    public void execute(UUID courseId) {
        log.debug("Deleting course with ID: {}", courseId);

        var course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.debug("Course with ID: {} not found", courseId);
                    return new CourseNotFoundException("Course not found");
                });

        courseRepository.delete(course);
        log.debug("Course deleted successfully for course with ID: {}", courseId);
    }
}
