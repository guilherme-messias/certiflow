package io.github.guilhermemessias.certiflow.modules.user.services;

import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.AuthenticateUserRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.response.AuthenticateUserResponseDTO;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import io.github.guilhermemessias.certiflow.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuthenticateUser {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    public AuthenticateUserResponseDTO execute(AuthenticateUserRequestDTO authenticateUserRequestDTO) {
        log.debug("Authenticating user with email: {}", authenticateUserRequestDTO.email());

        UserEntity userEntity = userRepository.findByEmail(authenticateUserRequestDTO.email()).stream().findFirst().orElseThrow(
                () -> new AccessDeniedException("User or password is incorrect")
        );

        boolean isPasswordValid = passwordEncoder.matches(authenticateUserRequestDTO.password(), userEntity.getPassword());

        if (!isPasswordValid) {
            log.debug("Invalid password for user with email: {}", authenticateUserRequestDTO.email());
            throw new AccessDeniedException("User or password is incorrect");
        }

        JwtService.TokenPair tokens = jwtService.generateTokens(userEntity);
        return new AuthenticateUserResponseDTO(tokens.accessToken(), "Bearer",
                JwtService.ACCESS_TOKEN_EXPIRATION_SECONDS, tokens.refreshToken());
        //TODO: Implement 2FA verification if enabled for the user
    }
}
