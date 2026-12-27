package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.entities.User;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    // clés de test, sans valeur en dehors des tests
    private static final String KEY = Base64.getEncoder().encodeToString("cle-de-test-0123456789-0123456789".getBytes());
    private static final String OTHER_KEY = Base64.getEncoder().encodeToString("autre-cle-0123456789-0123456789-x".getBytes());

    private JwtService jwtService;
    private final User user = new User();

    @BeforeEach
    void setUp() {
        jwtService = service(KEY, 60_000L);
        user.setLogin("agent");
    }

    private static JwtService service(String key, long expirationMs) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", key);
        ReflectionTestUtils.setField(service, "expirationMs", expirationMs);
        return service;
    }

    // le login se relit dans le token généré
    @Test
    void tokenContainsTheLogin() {
        assertThat(jwtService.extractLogin(jwtService.generateToken(user))).isEqualTo("agent");
    }

    // un token expiré est refusé
    @Test
    void expiredTokenIsRejected() {
        String token = service(KEY, -1_000L).generateToken(user);

        assertThrows(ExpiredJwtException.class, () -> jwtService.extractLogin(token));
    }

    // un token signé avec une autre clé est refusé
    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String token = service(OTHER_KEY, 60_000L).generateToken(user);

        assertThrows(SignatureException.class, () -> jwtService.extractLogin(token));
    }
}
