package io.github.guilhermemessias.certiflow.modules.enrollment.services;

import io.github.guilhermemessias.certiflow.exceptions.EnrollmentNotFoundException;
import io.github.guilhermemessias.certiflow.modules.enrollment.EnrollmentEntity;
import io.github.guilhermemessias.certiflow.modules.enrollment.repositories.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindEnrollmentByIDTest {
    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private FindEnrollmentByID findEnrollmentByID;

    @Test
    void shouldFindEnrollmentForStudent() {
        UUID enrollmentId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        EnrollmentEntity enrollment = new EnrollmentEntity();
        when(enrollmentRepository.findByIdAndStudentId(enrollmentId, studentId)).thenReturn(Optional.of(enrollment));

        assertSame(enrollment, findEnrollmentByID.execute(enrollmentId, studentId));
        verify(enrollmentRepository).findByIdAndStudentId(enrollmentId, studentId);
    }

    @Test
    void shouldRejectMissingOrOtherStudentsEnrollment() {
        UUID enrollmentId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        when(enrollmentRepository.findByIdAndStudentId(enrollmentId, studentId)).thenReturn(Optional.empty());

        assertThrows(EnrollmentNotFoundException.class, () -> findEnrollmentByID.execute(enrollmentId, studentId));
        verify(enrollmentRepository).findByIdAndStudentId(enrollmentId, studentId);
    }
}
