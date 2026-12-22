package io.github.guilhermemessias.certiflow.modules.Instructor.services;

import io.github.guilhermemessias.certiflow.exceptions.UserNotFoundException;
import io.github.guilhermemessias.certiflow.modules.Instructor.dtos.request.PromoteUserToInstructorRequestDTO;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromoteUserToInstructorTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PromoteUserToInstructor promoteUserToInstructor;

    @Test
    void shouldPromoteAndSaveUser() {
        UUID userId = UUID.randomUUID();
        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setRole(Role.ROLE_STUDENT);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        UserEntity result = promoteUserToInstructor.execute(new PromoteUserToInstructorRequestDTO(userId.toString()));

        assertSame(user, result);
        assertEquals(Role.ROLE_INSTRUCTOR, result.getRole());
        verify(userRepository).save(user);
    }

    @Test
    void shouldRejectMissingUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () ->
                promoteUserToInstructor.execute(new PromoteUserToInstructorRequestDTO(userId.toString())));
        verify(userRepository, never()).save(any());
    }
}
