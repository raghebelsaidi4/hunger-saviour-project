package com.hunger.saviour.portal;

import com.hunger.saviour.portal.dto.RsaKeyConfigurationProperties;
import com.hunger.saviour.portal.service.AuthenticationService;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationServiceTest {

    private KeyPair keys;
    private AuthenticationService service;

    @BeforeEach
    void setUp() throws Exception {
        keys = newKeyPair();
        // validateToken only needs the public key
        service = new AuthenticationService(null, null, null, null,
                new RsaKeyConfigurationProperties(
                        (RSAPublicKey) keys.getPublic(),
                        (RSAPrivateKey) keys.getPrivate()));
    }

    @Test
    void shouldAcceptValidToken() throws Exception {
        String token = token(keys, Instant.now().plusSeconds(3600));

        assertTrue(service.validateToken(token));
    }

    @Test
    void shouldRejectExpiredToken() throws Exception {
        String token = token(keys, Instant.now().minusSeconds(3600));

        assertFalse(service.validateToken(token));
    }

    @Test
    void shouldRejectTokenSignedWithAnotherKey() throws Exception {
        String token = token(newKeyPair(), Instant.now().plusSeconds(3600));

        assertFalse(service.validateToken(token));
    }

    @Test
    void shouldRejectMalformedToken() throws Exception {
        assertFalse(service.validateToken("not-a-token"));
    }

    private static KeyPair newKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private static String token(KeyPair pair, Instant expiresAt) {
        RSAKey jwk = new RSAKey.Builder((RSAPublicKey) pair.getPublic())
                .privateKey((RSAPrivateKey) pair.getPrivate())
                .build();
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(jwk)));

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("test1")
                .issuedAt(expiresAt.minusSeconds(60))
                .expiresAt(expiresAt)
                .build();

        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }
}