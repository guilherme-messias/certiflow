package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.Instructor.InstructorEntity;
import io.github.guilhermemessias.certiflow.modules.Instructor.repositories.InstructorRepository;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.PatchCourseMetadataRequestDTO;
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
class PatchCourseMetadataTest {
    @Mock
    private CourseRepository courseRepository;

    @Mock
    private InstructorRepository instructorRepository;

    @InjectMocks
    private PatchCourseMetadata patchCourseMetadata;

    @Test
    void shouldPartiallyUpdateCourseMetadata() {
        CourseEntity courseEntity = new CourseEntity();
        UUID courseId = UUID.randomUUID();
        courseEntity.setId(courseId);

        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", "Nova Categoria", null);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(courseRepository.save(any())).thenReturn(courseEntity);

        assertEquals(CourseEntity.class, patchCourseMetadata.execute(requestDTO, courseId).getClass());
    }

    @Test
    void shouldUpdateCourseMetadataWithNewInstructor() {
        CourseEntity courseEntity = new CourseEntity();
        UUID courseId = UUID.randomUUID();
        courseEntity.setId(courseId);

        UUID instructorId = UUID.randomUUID();
        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", "Nova Categoria", instructorId.toString());

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(instructorRepository.findById(instructorId)).thenReturn(Optional.of(new InstructorEntity()));
        when(courseRepository.save(any())).thenReturn(courseEntity);

        assertEquals(CourseEntity.class, patchCourseMetadata.execute(requestDTO, courseId).getClass());
    }

    @Test
    void shouldReturnCourseNotFoundExceptionWhenCourseDoesNotExist() {
        UUID courseId = UUID.randomUUID();
        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", "Nova Categoria", null);

        assertThrows(RuntimeException.class, () -> {
            patchCourseMetadata.execute(requestDTO, courseId);
        });
    }

    @Test
    void shouldReturnInstructorNotFoundExceptionWhenInstructorDoesNotExist() {
        CourseEntity courseEntity = new CourseEntity();
        UUID courseId = UUID.randomUUID();
        courseEntity.setId(courseId);

        UUID instructorId = UUID.randomUUID();
        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", "Nova Categoria", instructorId.toString());

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(instructorRepository.findById(instructorId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            patchCourseMetadata.execute(requestDTO, courseId);
        });
    }



}