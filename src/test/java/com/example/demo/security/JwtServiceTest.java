package com.example.demo.security;

import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {
    private static final SecretKey SECRET_KEY = new SecretKeySpec(
            "test-secret-key-that-is-at-least-32-bytes".getBytes(StandardCharsets.UTF_8),
            "HmacSHA256"
    );

    @Test
    void generatesSignedTokenWithUserClaims() {
        NimbusJwtEncoder encoder = NimbusJwtEncoder.withSecretKey(SECRET_KEY)
                .algorithm(MacAlgorithm.HS256)
                .build();
        JwtService jwtService = new JwtService(encoder, "https://todo-api.local", 3600);
        UserEntity user = new UserEntity();
        user.setId(7);
        user.setUsername("anvar");
        user.setRole(UserRole.USER);

        String token = jwtService.generateToken(user);

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(SECRET_KEY)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("https://todo-api.local"));
        Jwt jwt = decoder.decode(token);
        assertThat(jwt.getSubject()).isEqualTo("anvar");
        assertThat(jwt.getIssuer().toString()).isEqualTo("https://todo-api.local");
        assertThat(jwt.getClaimAsString("role")).isEqualTo("USER");
        assertThat(((Number) jwt.getClaim("userId")).longValue()).isEqualTo(7L);
        assertThat(jwt.getExpiresAt()).isAfter(jwt.getIssuedAt());
    }
}
