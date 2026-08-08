package com.example.demo.security;

import com.example.demo.user.entity.UserEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.UUID;

@Service
public class JwtService {
    private static final String ACCESS_TOKEN_TYPE = "access";
    private static final String REFRESH_TOKEN_TYPE = "refresh";

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder refreshTokenDecoder;
    private final String issuer;
    private final long accessTokenExpirationSeconds;
    private final long refreshTokenExpirationSeconds;

    public JwtService(
            JwtEncoder jwtEncoder,
            SecretKey secretKey,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.expiration-seconds}") long accessTokenExpirationSeconds,
            @Value("${jwt.refresh-expiration-seconds}") long refreshTokenExpirationSeconds
    ) {
        if (accessTokenExpirationSeconds <= 0) {
            throw new IllegalArgumentException("jwt.expiration-seconds must be greater than zero");
        }
        if (refreshTokenExpirationSeconds <= 0) {
            throw new IllegalArgumentException("jwt.refresh-expiration-seconds must be greater than zero");
        }
        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
        this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        OAuth2TokenValidator<Jwt> refreshTokenValidator = new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                new JwtClaimValidator<String>("tokenType", REFRESH_TOKEN_TYPE::equals)
        );
        decoder.setJwtValidator(refreshTokenValidator);
        this.refreshTokenDecoder = decoder;
    }

    public String generateAccessToken(UserEntity user) {
        return generateToken(user, ACCESS_TOKEN_TYPE, accessTokenExpirationSeconds, true);
    }

    public String generateRefreshToken(UserEntity user) {
        return generateToken(user, REFRESH_TOKEN_TYPE, refreshTokenExpirationSeconds, false);
    }

    public Jwt decodeRefreshToken(String refreshToken) {
        return refreshTokenDecoder.decode(refreshToken);
    }

    private String generateToken(UserEntity user, String tokenType, long expirationSeconds, boolean includeRole) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationSeconds))
                .id(UUID.randomUUID().toString())
                .subject(user.getUsername())
                .claim("userId", user.getId())
                .claim("tokenType", tokenType);
        if (includeRole) {
            claimsBuilder.claim("role", user.getRole().name());
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claimsBuilder.build())).getTokenValue();
    }

    public long getAccessTokenExpirationSeconds() {
        return accessTokenExpirationSeconds;
    }

    public long getRefreshTokenExpirationSeconds() {
        return refreshTokenExpirationSeconds;
    }
}
