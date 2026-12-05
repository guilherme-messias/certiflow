package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.Instructor.repositories.InstructorRepository;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.PatchCourseMetadataRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.modules.exceptions.InstructorNotFoundException;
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
    private InstructorRepository instructorRepository;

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

            var instructor = instructorRepository.findById(instructorId)
                    .orElseThrow(() -> {
                        log.debug("Instructor with ID: {} not found", instructorId);
                        return new InstructorNotFoundException("Instructor not found");
                    });

            course.setInstructor(instructor);
        }

        log.debug("Course metadata updated successfully for course with ID: {}", courseId);
        return courseRepository.save(course);
    }

}
