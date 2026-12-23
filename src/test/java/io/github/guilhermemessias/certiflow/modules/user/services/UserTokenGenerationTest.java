package io.github.guilhermemessias.certiflow.modules.user.services;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.AuthenticateUserRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.dtos.request.RefreshUserTokenRequestDTO;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import io.github.guilhermemessias.certiflow.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserTokenGenerationTest {
    private static final String SECRET = "test-secret";
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthenticateUser authenticateUser;
    private RefreshUserToken refreshUserToken;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtService = spy(new JwtService(SECRET));
        authenticateUser = new AuthenticateUser();
        ReflectionTestUtils.setField(authenticateUser, "userRepository", userRepository);
        ReflectionTestUtils.setField(authenticateUser, "passwordEncoder", passwordEncoder);
        ReflectionTestUtils.setField(authenticateUser, "jwtService", jwtService);
        refreshUserToken = new RefreshUserToken();
        ReflectionTestUtils.setField(refreshUserToken, "userRepository", userRepository);
        ReflectionTestUtils.setField(refreshUserToken, "jwtService", jwtService);
        ReflectionTestUtils.setField(refreshUserToken, "jwtSecret", SECRET);
        user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setRole(Role.ROLE_STUDENT);
        user.setPasswordHash("hash");
    }

    @Test
    void authenticationAndRefreshGenerateValidTokenPairs() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(List.of(user));
        when(passwordEncoder.matches("password", "hash")).thenReturn(true);
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        long before = Instant.now().getEpochSecond();

        var authentication = authenticateUser.execute(new AuthenticateUserRequestDTO("user@example.com", "password"));
        var refresh = refreshUserToken.execute(new RefreshUserTokenRequestDTO(authentication.refreshToken()));
        long after = Instant.now().getEpochSecond();

        assertEquals("Bearer", authentication.tokenType());
        assertEquals(3600L, authentication.expiresIn());
        assertEquals("Bearer", refresh.tokenType());
        assertEquals(3600L, refresh.expiresIn());
        assertToken(authentication.accessToken(), before, after, 3600, "access");
        assertToken(authentication.refreshToken(), before, after, 604800, "refresh");
        assertToken(refresh.accessToken(), before, after, 3600, "access");
        assertToken(refresh.refreshToken(), before, after, 604800, "refresh");
        verify(jwtService, times(2)).generateTokens(user);
    }

    @Test
    void invalidPasswordDoesNotGenerateTokens() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(List.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThrows(AccessDeniedException.class,
                () -> authenticateUser.execute(new AuthenticateUserRequestDTO("user@example.com", "wrong")));
        verify(jwtService, never()).generateTokens(any());
    }

    @Test
    void invalidRefreshTokenDoesNotGenerateTokens() {
        assertThrows(BadCredentialsException.class,
                () -> refreshUserToken.execute(new RefreshUserTokenRequestDTO("invalid")));
        verify(jwtService, never()).generateTokens(any());
    }

    @Test
    void accessTokenAndLegacyTokenCannotBeUsedForRefresh() {
        String accessToken = jwtService.generateTokens(user).accessToken();
        String legacyToken = JWT.create()
                .withIssuer("certiflow")
                .withSubject(user.getId().toString())
                .withExpiresAt(Instant.now().plusSeconds(3600))
                .sign(Algorithm.HMAC256(SECRET));
        clearInvocations(jwtService);

        assertThrows(BadCredentialsException.class,
                () -> refreshUserToken.execute(new RefreshUserTokenRequestDTO(accessToken)));
        assertThrows(BadCredentialsException.class,
                () -> refreshUserToken.execute(new RefreshUserTokenRequestDTO(legacyToken)));
        verify(jwtService, never()).generateTokens(any());
        verifyNoInteractions(userRepository);
    }

    private void assertToken(String token, long before, long after, long lifetime, String tokenType) {
        DecodedJWT decoded = JWT.require(Algorithm.HMAC256(SECRET))
                .withIssuer("certiflow")
                .build()
                .verify(token);
        assertEquals(user.getId().toString(), decoded.getSubject());
        assertEquals(user.getRole().name(), decoded.getClaim("role").asString());
        assertEquals(tokenType, decoded.getClaim("token_type").asString());
        long expiration = decoded.getExpiresAt().toInstant().getEpochSecond();
        assertTrue(expiration >= before + lifetime && expiration <= after + lifetime);
    }
}
