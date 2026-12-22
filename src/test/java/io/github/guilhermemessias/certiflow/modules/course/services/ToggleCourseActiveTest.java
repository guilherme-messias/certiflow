package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.ToggleCourseActiveRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ToggleCourseActiveTest {
    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private ToggleCourseActive toggleCourseActive;

    @Test
    void shouldToggleCourseActiveStatus() {
        CourseEntity courseEntity = new CourseEntity();
        UUID courseId = UUID.randomUUID();
        courseEntity.setId(courseId);
        courseEntity.setActive(true);

        ToggleCourseActiveRequestDTO requestDTO = new ToggleCourseActiveRequestDTO(false);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(courseRepository.save(any())).thenReturn(courseEntity);

        assertSame(courseEntity, toggleCourseActive.execute(requestDTO, courseId));
        assertFalse(courseEntity.isActive());
        verify(courseRepository).save(courseEntity);
    }

    @Test
    void shouldRejectMissingCourse() {
        UUID courseId = UUID.randomUUID();
        ToggleCourseActiveRequestDTO requestDTO = new ToggleCourseActiveRequestDTO(true);

        assertThrows(CourseNotFoundException.class, () -> toggleCourseActive.execute(requestDTO, courseId));
        verify(courseRepository, never()).save(any());
    }
}