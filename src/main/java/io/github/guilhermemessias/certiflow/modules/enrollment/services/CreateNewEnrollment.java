package io.github.guilhermemessias.certiflow.modules.enrollment.services;

import io.github.guilhermemessias.certiflow.exceptions.AlreadyEnrolledException;
import io.github.guilhermemessias.certiflow.exceptions.CourseInactiveException;
import io.github.guilhermemessias.certiflow.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.exceptions.UserNotFoundException;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.enrollment.EnrollmentEntity;
import io.github.guilhermemessias.certiflow.modules.enrollment.repositories.EnrollmentRepository;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class CreateNewEnrollment {
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    public EnrollmentEntity execute(UUID courseId,  UUID studentId) {
        log.debug("Creating a new enrollment");

        log.debug("Searching for student with ID: {}", studentId);

        var student = userRepository.findById(studentId)
                .orElseThrow(() -> {
                    log.debug("Student with ID: {} not found", studentId);
                    return new UserNotFoundException("Student not found");
                });

        log.debug("Searching for course with ID: {}", courseId);

        var course = courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.debug("Course with ID: {} not found", courseId);
                    return new CourseNotFoundException("Course not found");
                });

        if (!course.isActive()) {
            log.debug("Course with ID: {} is not active", courseId);
            throw new CourseInactiveException("Course is not active");
        }

        log.debug("Course found, searching if already an enrollment for student with ID: {} in course with ID: {}",
                studentId, courseId);

        var existingEnrollment = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId);

        if (existingEnrollment != null) {
            log.debug("Enrollment already exists for student with ID: {} in course with ID: {}",
                    studentId, courseId);
            throw new AlreadyEnrolledException("Student is already enrolled in this course");
        }

        EnrollmentEntity newEnrollment = new EnrollmentEntity();
        newEnrollment.setStudent(student);
        newEnrollment.setCourse(course);

        log.debug("Enrollment created successfully");
        return enrollmentRepository.save(newEnrollment);
    }

}
