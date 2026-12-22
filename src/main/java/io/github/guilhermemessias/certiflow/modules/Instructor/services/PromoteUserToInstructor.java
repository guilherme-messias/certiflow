package io.github.guilhermemessias.certiflow.modules.Instructor.services;

import io.github.guilhermemessias.certiflow.exceptions.UserNotFoundException;
import io.github.guilhermemessias.certiflow.modules.Instructor.dtos.request.PromoteUserToInstructorRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class PromoteUserToInstructor {
    @Autowired
    private UserRepository userRepository;

    public UserEntity execute(PromoteUserToInstructorRequestDTO promoteUserToInstructorRequestDTO) {
        UUID userId = UUID.fromString(promoteUserToInstructorRequestDTO.userId());

        log.debug("Promoting user with ID: {} to instructor", userId);

        log.debug("Searching for user with ID: {}", userId);
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> {
            log.debug("User with ID: {} not found", userId);
            return new UserNotFoundException("User not found");
        });

        log.debug("Altering user role to INSTRUCTOR for user with ID: {}", userId);
        user.setRole(Role.ROLE_INSTRUCTOR);
        return userRepository.save(user);
    }
}
