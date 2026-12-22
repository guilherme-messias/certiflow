package io.github.guilhermemessias.certiflow.modules.enrollment.services;

import io.github.guilhermemessias.certiflow.exceptions.AlreadyEnrolledException;
import io.github.guilhermemessias.certiflow.exceptions.CourseInactiveException;
import io.github.guilhermemessias.certiflow.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.exceptions.UserNotFoundException;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.enrollment.EnrollmentEntity;
import io.github.guilhermemessias.certiflow.modules.enrollment.repositories.EnrollmentRepository;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateNewEnrollmentTest {
    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private CreateNewEnrollment createNewEnrollment;

    @Test
    void shouldEnrollStudentInActiveCourse() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UserEntity student = new UserEntity();
        CourseEntity course = new CourseEntity();
        course.setActive(true);
        when(userRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(enrollmentRepository.save(any(EnrollmentEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EnrollmentEntity result = createNewEnrollment.execute(courseId, studentId);

        assertSame(student, result.getStudent());
        assertSame(course, result.getCourse());
        verify(enrollmentRepository).findByStudentIdAndCourseId(studentId, courseId);
        verify(enrollmentRepository).save(result);
    }

    @Test
    void shouldRejectMissingStudent() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(userRepository.findById(studentId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> createNewEnrollment.execute(courseId, studentId));
        verifyNoInteractions(courseRepository, enrollmentRepository);
    }

    @Test
    void shouldRejectMissingCourse() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(userRepository.findById(studentId)).thenReturn(Optional.of(new UserEntity()));
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThrows(CourseNotFoundException.class, () -> createNewEnrollment.execute(courseId, studentId));
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void shouldRejectInactiveCourse() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        CourseEntity course = new CourseEntity();
        course.setActive(false);
        when(userRepository.findById(studentId)).thenReturn(Optional.of(new UserEntity()));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        assertThrows(CourseInactiveException.class, () -> createNewEnrollment.execute(courseId, studentId));
        verifyNoInteractions(enrollmentRepository);
    }

    @Test
    void shouldRejectDuplicateEnrollment() {
        UUID studentId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        CourseEntity course = new CourseEntity();
        course.setActive(true);
        when(userRepository.findById(studentId)).thenReturn(Optional.of(new UserEntity()));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId))
                .thenReturn(new EnrollmentEntity());

        assertThrows(AlreadyEnrolledException.class, () -> createNewEnrollment.execute(courseId, studentId));
        verify(enrollmentRepository, never()).save(any());
    }
}
