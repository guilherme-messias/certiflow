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
    public static final String TOKEN_TYPE_CLAIM = "token_type";
    public static final String ACCESS_TOKEN_TYPE = "access";
    public static final String REFRESH_TOKEN_TYPE = "refresh";
    private static final long REFRESH_TOKEN_EXPIRATION_SECONDS = 604800L;
    private final String jwtSecret;

    public JwtService(@Value("${jwt.secret}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public TokenPair generateTokens(UserEntity user) {
        Algorithm algorithm = Algorithm.HMAC256(jwtSecret);
        String accessToken = generateToken(user, algorithm, ACCESS_TOKEN_EXPIRATION_SECONDS, ACCESS_TOKEN_TYPE);
        String refreshToken = generateToken(user, algorithm, REFRESH_TOKEN_EXPIRATION_SECONDS, REFRESH_TOKEN_TYPE);
        return new TokenPair(accessToken, refreshToken);
    }

    private String generateToken(UserEntity user, Algorithm algorithm, long expirationSeconds, String tokenType) {
        return JWT.create()
                .withIssuer("certiflow")
                .withSubject(user.getId().toString())
                .withClaim("role", user.getRole().name())
                .withClaim(TOKEN_TYPE_CLAIM, tokenType)
                .withExpiresAt(Instant.now().plusSeconds(expirationSeconds))
                .sign(algorithm);
    }

    public record TokenPair(String accessToken, String refreshToken) {
    }
}
