package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.PatchCourseMetadataRequestDTO;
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

        ToggleCourseActiveRequestDTO requestDTO = new ToggleCourseActiveRequestDTO(false);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(courseRepository.save(any())).thenReturn(courseEntity);

        assertEquals(CourseEntity.class, toggleCourseActive.execute(requestDTO, courseId).getClass());
    }

}