package io.github.guilhermemessias.certiflow.modules.user.services;

import io.github.guilhermemessias.certiflow.exceptions.UserAlreadyExistsException;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.CreateNewUserRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CreateNewUser {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserEntity execute(CreateNewUserRequestDTO newUser) {
        log.debug("Searching for existing user with email: {}", newUser.email());

        UserEntity existingUser = userRepository.findByEmail(newUser.email()).stream().findFirst().orElse(null);

        if (existingUser != null) {
            log.debug("User with email {} already exists", newUser.email());
            throw new UserAlreadyExistsException("User with email " + newUser.email() + " already exists");
        }

        log.debug("Creating new user with email: {}", newUser.email());

        String encodedPassword = passwordEncoder.encode(newUser.password());

        UserEntity userEntity = new UserEntity();
        userEntity.setName(newUser.name());
        userEntity.setEmail(newUser.email());
        userEntity.setPasswordHash(encodedPassword);
        userEntity.setRole(Role.ROLE_STUDENT);

        userRepository.save(userEntity);

        log.debug("Created user with email: {}", newUser.email());
        return userEntity;
    }
}
