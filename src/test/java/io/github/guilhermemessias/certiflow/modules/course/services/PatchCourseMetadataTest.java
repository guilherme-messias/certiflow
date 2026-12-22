package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.PatchCourseMetadataRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.exceptions.CourseNotFoundException;
import io.github.guilhermemessias.certiflow.exceptions.InstructorNotFoundException;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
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
class PatchCourseMetadataTest {
    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PatchCourseMetadata patchCourseMetadata;

    @Test
    void shouldPartiallyUpdateCourseMetadata() {
        CourseEntity courseEntity = new CourseEntity();
        UUID courseId = UUID.randomUUID();
        courseEntity.setId(courseId);
        UserEntity instructor = new UserEntity();
        courseEntity.setInstructor(instructor);

        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", null, null);
        courseEntity.setCategory("Categoria original");

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(courseRepository.save(any())).thenReturn(courseEntity);

        assertSame(courseEntity, patchCourseMetadata.execute(requestDTO, courseId));
        assertEquals("Novo Nome", courseEntity.getName());
        assertEquals("Categoria original", courseEntity.getCategory());
        assertSame(instructor, courseEntity.getInstructor());
        verify(courseRepository).save(courseEntity);
        verify(userRepository, never()).findById(any());
    }

    @Test
    void shouldUpdateCourseMetadataWithNewInstructor() {
        CourseEntity courseEntity = new CourseEntity();
        UUID courseId = UUID.randomUUID();
        courseEntity.setId(courseId);

        UUID instructorId = UUID.randomUUID();
        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", "Nova Categoria", instructorId.toString());
        UserEntity instructor = new UserEntity();
        instructor.setId(instructorId);
        instructor.setRole(Role.ROLE_INSTRUCTOR);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(userRepository.findById(instructorId)).thenReturn(Optional.of(instructor));
        when(courseRepository.save(any())).thenReturn(courseEntity);

        assertSame(courseEntity, patchCourseMetadata.execute(requestDTO, courseId));
        assertEquals("Novo Nome", courseEntity.getName());
        assertEquals("Nova Categoria", courseEntity.getCategory());
        assertSame(instructor, courseEntity.getInstructor());
        verify(courseRepository).save(courseEntity);
    }

    @Test
    void shouldReturnCourseNotFoundExceptionWhenCourseDoesNotExist() {
        UUID courseId = UUID.randomUUID();
        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", "Nova Categoria", null);

        assertThrows(CourseNotFoundException.class, () -> patchCourseMetadata.execute(requestDTO, courseId));
        verify(courseRepository, never()).save(any());
    }

    @Test
    void shouldReturnInstructorNotFoundExceptionWhenInstructorDoesNotExist() {
        CourseEntity courseEntity = new CourseEntity();
        UUID courseId = UUID.randomUUID();
        courseEntity.setId(courseId);

        UUID instructorId = UUID.randomUUID();
        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", "Nova Categoria", instructorId.toString());

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(userRepository.findById(instructorId)).thenReturn(Optional.empty());

        assertThrows(InstructorNotFoundException.class, () -> patchCourseMetadata.execute(requestDTO, courseId));
    }
    
    @Test
    void shouldReturnInstructorNotFoundExceptionWhenUserIsNotInstructor() {
        CourseEntity courseEntity = new CourseEntity();
        UUID courseId = UUID.randomUUID();
        courseEntity.setId(courseId);

        UUID instructorId = UUID.randomUUID();
        PatchCourseMetadataRequestDTO requestDTO = new PatchCourseMetadataRequestDTO("Novo Nome", "Nova Categoria", instructorId.toString());
        UserEntity user = new UserEntity();
        user.setId(instructorId);
        user.setRole(Role.ROLE_STUDENT);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(courseEntity));
        when(userRepository.findById(instructorId)).thenReturn(Optional.of(user));

        assertThrows(InstructorNotFoundException.class, () -> patchCourseMetadata.execute(requestDTO, courseId));
        verify(courseRepository, never()).save(any());
    }

}