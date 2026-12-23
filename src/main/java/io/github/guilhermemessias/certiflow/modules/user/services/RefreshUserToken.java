package io.github.guilhermemessias.certiflow.modules.user.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.RefreshUserTokenRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.response.RefreshUserTokenResponseDTO;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import io.github.guilhermemessias.certiflow.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class RefreshUserToken {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public RefreshUserTokenResponseDTO execute(RefreshUserTokenRequestDTO refreshUserTokenRequestDTO) {
        log.debug("Refreshing user token");

        Algorithm algorithm = Algorithm.HMAC256(jwtSecret);

        DecodedJWT decodedJWT;
        try {
            decodedJWT = JWT.require(algorithm)
                    .withIssuer("certiflow")
                    .withClaim(JwtService.TOKEN_TYPE_CLAIM, JwtService.REFRESH_TOKEN_TYPE)
                    .build()
                    .verify(refreshUserTokenRequestDTO.refreshToken());
        } catch (JWTVerificationException ex) {
            throw new BadCredentialsException("Invalid or expired refresh token", ex);
        }

        String subject = decodedJWT.getSubject();
        UUID userId = UUID.fromString(subject);

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new AccessDeniedException("Invalid refresh token"));

        JwtService.TokenPair tokens = jwtService.generateTokens(user);
        return new RefreshUserTokenResponseDTO(tokens.accessToken(), "Bearer",
                JwtService.ACCESS_TOKEN_EXPIRATION_SECONDS, tokens.refreshToken());
    }

}
