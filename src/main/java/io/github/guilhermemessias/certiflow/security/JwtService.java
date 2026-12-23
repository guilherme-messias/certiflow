package io.github.guilhermemessias.certiflow.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {
    public static final long ACCESS_TOKEN_EXPIRATION_SECONDS = 3600L;
    private static final long REFRESH_TOKEN_EXPIRATION_SECONDS = 604800L;
    private final String jwtSecret;

    public JwtService(@Value("${jwt.secret}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public TokenPair generateTokens(UserEntity user) {
        Algorithm algorithm = Algorithm.HMAC256(jwtSecret);
        String accessToken = generateToken(user, algorithm, ACCESS_TOKEN_EXPIRATION_SECONDS);
        String refreshToken = generateToken(user, algorithm, REFRESH_TOKEN_EXPIRATION_SECONDS);
        return new TokenPair(accessToken, refreshToken);
    }

    private String generateToken(UserEntity user, Algorithm algorithm, long expirationSeconds) {
        return JWT.create()
                .withIssuer("certiflow")
                .withSubject(user.getId().toString())
                .withClaim("role", user.getRole().name())
                .withExpiresAt(Instant.now().plusSeconds(expirationSeconds))
                .sign(algorithm);
    }

    public record TokenPair(String accessToken, String refreshToken) {
    }
}
