package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.Instructor.InstructorEntity;
import io.github.guilhermemessias.certiflow.modules.Instructor.repositories.InstructorRepository;
import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.CreateNewCourseRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
import io.github.guilhermemessias.certiflow.modules.exceptions.InstructorNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateNewCourseTest {
    @Mock
    private InstructorRepository instructorRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CreateNewCourse createNewCourse;


    @Test
    void shouldCreateNewCourse() {
        CreateNewCourseRequestDTO request = new CreateNewCourseRequestDTO("Course Name",
                "Category", UUID.randomUUID().toString());

        when(instructorRepository.findById(any())).thenReturn(Optional.of(new InstructorEntity()));
        when(courseRepository.save(any())).thenReturn(new CourseEntity());

        assertEquals(CourseEntity.class, createNewCourse.execute(request).getClass());
    }

    @Test
    void shouldReturnInstructorNotFoundExceptionWhenInstructorDoesNotExist() {
        CreateNewCourseRequestDTO request = new CreateNewCourseRequestDTO("Course Name",
                "Category", UUID.randomUUID().toString());

        assertThrows(InstructorNotFoundException.class, () -> {
            createNewCourse.execute(request);
        });
        verify(instructorRepository).findById(any());
        verify(courseRepository, never()).save(any());
    }
}