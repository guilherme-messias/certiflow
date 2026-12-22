package io.github.guilhermemessias.certiflow.modules.enrollment.services;

import io.github.guilhermemessias.certiflow.exceptions.EnrollmentNotFoundException;
import io.github.guilhermemessias.certiflow.modules.enrollment.EnrollmentEntity;
import io.github.guilhermemessias.certiflow.modules.enrollment.repositories.EnrollmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class FindEnrollmentByID {
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    public EnrollmentEntity execute(UUID enrollmentId, UUID studentId) {
        log.debug("Searching for enrollment with ID: {} for student with ID: {}", enrollmentId, studentId);
        return enrollmentRepository.findByIdAndStudentId(enrollmentId, studentId)
                .orElseThrow(() -> {
                    log.debug("Enrollment with ID: {} not found for student with ID: {}", enrollmentId, studentId);
                    return new EnrollmentNotFoundException("Enrollment not found");
                });
    }
}
