package io.github.guilhermemessias.certiflow.modules.course.services;

import io.github.guilhermemessias.certiflow.modules.course.CourseEntity;
import io.github.guilhermemessias.certiflow.modules.course.dtos.request.CreateNewCourseRequestDTO;
import io.github.guilhermemessias.certiflow.modules.course.repositories.CourseRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateNewCourseTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CreateNewCourse createNewCourse;


    @Test
    void shouldCreateNewCourse() {
        CreateNewCourseRequestDTO request = new CreateNewCourseRequestDTO("Course Name",
                "Category", UUID.randomUUID().toString());

        UserEntity instructor = new UserEntity();
        instructor.setId(UUID.fromString(request.instructorId()));
        instructor.setRole(Role.ROLE_INSTRUCTOR);

        when(userRepository.findById(instructor.getId())).thenReturn(Optional.of(instructor));
        when(courseRepository.save(any(CourseEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CourseEntity course = createNewCourse.execute(request);
        assertEquals(request.name(), course.getName());
        assertEquals(request.category(), course.getCategory());
        assertSame(instructor, course.getInstructor());
        assertTrue(course.isActive());
        verify(courseRepository).save(course);
    }

    @Test
    void shouldReturnInstructorNotFoundExceptionWhenInstructorDoesNotExist() {
        CreateNewCourseRequestDTO request = new CreateNewCourseRequestDTO("Course Name",
                "Category", UUID.randomUUID().toString());

        assertThrows(InstructorNotFoundException.class, () -> {
            createNewCourse.execute(request);
        });
        verify(userRepository).findById(any());
        verify(courseRepository, never()).save(any());
    }

    @Test
    void shouldReturnInstructorNotFoundExceptionWhenUserIsNotInstructor() {
        CreateNewCourseRequestDTO request = new CreateNewCourseRequestDTO("Course Name",
                "Category", UUID.randomUUID().toString());
        UserEntity user = new UserEntity();
        user.setId(UUID.fromString(request.instructorId()));
        user.setRole(Role.ROLE_STUDENT);

        when(userRepository.findById(any())).thenReturn(Optional.of(user));

        assertThrows(InstructorNotFoundException.class, () -> createNewCourse.execute(request));
        verify(courseRepository, never()).save(any());
    }
}