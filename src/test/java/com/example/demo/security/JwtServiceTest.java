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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {
    private static final SecretKey SECRET_KEY = new SecretKeySpec(
            "test-secret-key-that-is-at-least-32-bytes".getBytes(StandardCharsets.UTF_8),
            "HmacSHA256"
    );

    @Test
    void generatesSignedAccessAndRefreshTokensWithExpectedClaims() {
        NimbusJwtEncoder encoder = NimbusJwtEncoder.withSecretKey(SECRET_KEY)
                .algorithm(MacAlgorithm.HS256)
                .build();
        JwtService jwtService = new JwtService(
                encoder,
                SECRET_KEY,
                "https://todo-api.local",
                3600,
                2_592_000
        );
        UserEntity user = new UserEntity();
        user.setId(7);
        user.setUsername("anvar");
        user.setRole(UserRole.USER);

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(SECRET_KEY)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("https://todo-api.local"));
        Jwt accessJwt = decoder.decode(accessToken);
        Jwt refreshJwt = jwtService.decodeRefreshToken(refreshToken);

        assertThat(accessJwt.getSubject()).isEqualTo("anvar");
        assertThat(accessJwt.getIssuer().toString()).isEqualTo("https://todo-api.local");
        assertThat(accessJwt.getClaimAsString("role")).isEqualTo("USER");
        assertThat(accessJwt.getClaimAsString("tokenType")).isEqualTo("access");
        assertThat(((Number) accessJwt.getClaim("userId")).longValue()).isEqualTo(7L);
        assertThat(accessJwt.getExpiresAt()).isAfter(accessJwt.getIssuedAt());

        assertThat(refreshJwt.getSubject()).isEqualTo("anvar");
        assertThat(refreshJwt.getClaimAsString("tokenType")).isEqualTo("refresh");
        assertThat(refreshJwt.hasClaim("role")).isFalse();
        assertThat(refreshJwt.getExpiresAt()).isAfter(accessJwt.getExpiresAt());
        assertThatThrownBy(() -> jwtService.decodeRefreshToken(accessToken))
                .isInstanceOf(org.springframework.security.oauth2.jwt.JwtException.class);
    }
}
