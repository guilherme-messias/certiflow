package io.github.guilhermemessias.certiflow.modules.user.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import io.github.guilhermemessias.certiflow.exceptions.UserNotFoundException;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.AuthenticateUserRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.response.AuthenticateUserResponseDTO;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
public class AuthenticateUser {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String jwtSecret;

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

        Algorithm algorithm = Algorithm.HMAC256(jwtSecret);
        String accessToken = JWT.create()
                .withIssuer("certiflow")
                .withSubject(userEntity.getId().toString())
                .withClaim("role", userEntity.getRole().name())
                .withExpiresAt(Instant.now().plusSeconds(3600))
                .sign(algorithm);
        return new AuthenticateUserResponseDTO(accessToken, "Bearer", 3600L);
        //TODO: Implement 2FA verification if enabled for the user
    }
}
