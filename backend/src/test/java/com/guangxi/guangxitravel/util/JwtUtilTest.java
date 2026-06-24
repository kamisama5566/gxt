package com.guangxi.guangxitravel.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    @Test
    void usesConfiguredSecretAndExpiration() {
        JwtUtil jwtUtil = new JwtUtil(
                "test-secret-key-with-enough-length-for-hmac-signing",
                60000L
        );

        String token = jwtUtil.generateToken("alice", "admin");
        Claims claims = jwtUtil.parseToken(token);

        assertThat(claims.getSubject()).isEqualTo("alice");
        assertThat(claims.get("role", String.class)).isEqualTo("admin");
        assertThat(claims.getExpiration().getTime() - claims.getIssuedAt().getTime()).isEqualTo(60000L);
    }
}
