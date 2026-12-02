package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.Instructor.InstructorEntity;
import io.github.guilhermemessias.certiflow.modules.Instructor.repositories.InstructorRepository;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.CreateNewCourseRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.exceptions.InstructorNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CreateNewCourse {
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private InstructorRepository instructorRepository;

    public CourseEntity execute(CreateNewCourseRequestDTO newCourse) {
        log.debug("Creating a new course");
        log.debug("Searching for instructor with ID: {}", newCourse.instructorId());
        InstructorEntity instructor = instructorRepository.findById(newCourse.instructorId())
                .orElseThrow(() -> {
                    log.debug("Instructor with ID: {} not found", newCourse.instructorId());
                    return new InstructorNotFoundException("Instructor not found");
                });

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
