package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.exceptions.CourseNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class FindCourseByID {
    @Autowired
    private CourseRepository courseRepository;

    @EntityGraph(attributePaths = {"instructor"})
    public CourseEntity execute(UUID courseId) {
        log.debug("Searching for course with ID: {}", courseId);
        return courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.debug("Course with ID: {} not found", courseId);
                    return new CourseNotFoundException("Course not found");
                });
    }

}
