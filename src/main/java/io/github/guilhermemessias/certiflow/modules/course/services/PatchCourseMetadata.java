package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.PatchCourseMetadataRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.exceptions.InstructorNotFoundException;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class PatchCourseMetadata {
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public CourseEntity execute(PatchCourseMetadataRequestDTO patchCourseMetadataRequestDTO, UUID courseId) {
        log.debug("Updating course metadata for course with ID: {}", courseId);

        CourseEntity course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.debug("Course with ID: {} not found", courseId);
                    return new CourseNotFoundException("Course not found");
                });

        if (patchCourseMetadataRequestDTO.name() != null) {
            course.setName(patchCourseMetadataRequestDTO.name());
        }

        if (patchCourseMetadataRequestDTO.category() != null) {
            course.setCategory(patchCourseMetadataRequestDTO.category());
        }

        if (patchCourseMetadataRequestDTO.instructorId() != null) {
            UUID instructorId = UUID.fromString(patchCourseMetadataRequestDTO.instructorId());
            log.debug("Searching for instructor with ID: {}", instructorId);

            var instructor = userRepository.findById(instructorId)
                    .orElseThrow(() -> {
                        log.debug("Instructor with ID: {} not found", instructorId);
                        return new InstructorNotFoundException("Instructor not found");
                    });

            if (instructor.getRole() != Role.ROLE_INSTRUCTOR) {
                log.debug("User with ID: {} is not an instructor", instructorId);
                throw new InstructorNotFoundException("User is not an instructor");
            }

            course.setInstructor(instructor);
        }

        log.debug("Course metadata updated successfully for course with ID: {}", courseId);
        return courseRepository.save(course);
    }
}
