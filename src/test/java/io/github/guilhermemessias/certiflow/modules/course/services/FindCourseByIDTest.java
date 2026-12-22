package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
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
class FindCourseByIDTest {
    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private FindCourseByID findCourseByID;

    @Test
    void shouldFindCourseById() {
        UUID courseId = UUID.randomUUID();
        CourseEntity course = new CourseEntity();
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        assertSame(course, findCourseByID.execute(courseId));
        verify(courseRepository).findById(courseId);
    }

    @Test
    void shouldRejectMissingCourse() {
        UUID courseId = UUID.randomUUID();
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThrows(CourseNotFoundException.class, () -> findCourseByID.execute(courseId));
    }
}
