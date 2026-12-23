package io.github.guilhermemessias.certiflow.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import io.github.guilhermemessias.certiflow.modules.user.enums.Role;
import io.github.guilhermemessias.certiflow.modules.user.repository.UserRepository;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {
    private static final String SECRET = "test-secret";
    private JwtAuthenticationFilter filter;
    private UserRepository userRepository;
    private UserEntity user;
    private JwtService.TokenPair tokens;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        filter = new JwtAuthenticationFilter();
        ReflectionTestUtils.setField(filter, "userRepository", userRepository);
        ReflectionTestUtils.setField(filter, "jwtSecret", SECRET);
        user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setRole(Role.ROLE_STUDENT);
        tokens = new JwtService(SECRET).generateTokens(user);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void accessTokenAuthenticatesUser() throws ServletException, IOException {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        MockHttpServletRequest request = requestWithToken(tokens.accessToken());
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertSame(user, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        assertNotNull(chain.getRequest());
    }

    @Test
    void refreshAndLegacyTokensCannotAuthenticate() throws ServletException, IOException {
        String legacyToken = JWT.create()
                .withIssuer("certiflow")
                .withSubject(user.getId().toString())
                .withExpiresAt(Instant.now().plusSeconds(3600))
                .sign(Algorithm.HMAC256(SECRET));

        for (String token : new String[]{tokens.refreshToken(), legacyToken}) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            MockFilterChain chain = new MockFilterChain();
            filter.doFilter(requestWithToken(token), response, chain);

            assertEquals(401, response.getStatus());
            assertNull(SecurityContextHolder.getContext().getAuthentication());
            assertNull(chain.getRequest());
        }
        verifyNoInteractions(userRepository);
    }

    private MockHttpServletRequest requestWithToken(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        return request;
    }
}
