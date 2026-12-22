package io.github.guilhermemessias.certiflow.modules.course.services;


import io.github.guilhermemessias.certiflow.exceptions.InstructorNotFoundException;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.CreateNewCourseRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class CreateNewCourse {
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    public CourseEntity execute(CreateNewCourseRequestDTO newCourse) {
        log.debug("Creating a new course");

        log.debug("Searching for instructor with ID: {}", newCourse.instructorId());

        UserEntity instructor = userRepository.findById(UUID.fromString(newCourse.instructorId()))
                .orElseThrow(() -> {
                    log.debug("Instructor with ID: {} not found", newCourse.instructorId());
                    return new InstructorNotFoundException("Instructor not found");
                });

        if (instructor.getRole() != Role.ROLE_INSTRUCTOR) {
            log.debug("User with ID: {} is not an instructor", newCourse.instructorId());
            throw new InstructorNotFoundException("User is not an instructor");
        }

        log.debug("Instructor found, creating the course");

        CourseEntity course = new CourseEntity();
        course.setName(newCourse.name());
        course.setCategory(newCourse.category());
        course.setActive(true);
        course.setInstructor(instructor);

        log.debug("Course created successfully");
        return courseRepository.save(course);
    }
}
