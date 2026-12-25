package com.example.labequipmentbookingsystem.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtUtilTest {

    private static final String SECRET = "UnitTestSecretKeyForJwtHs256SignatureMustBeLongEnough123456";

    @Test
    void generateAndParseToken() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 24, "test-issuer");
        String token = jwtUtil.generateToken(7L, "tester", "STUDENT");

        Claims claims = jwtUtil.parseToken(token);

        assertEquals("tester", claims.getSubject());
        assertEquals("test-issuer", claims.getIssuer());
        assertEquals(7L, ((Number) claims.get("uid")).longValue());
        assertEquals("STUDENT", claims.get("role"));
    }

    @Test
    void tokenSignedByAnotherKeyIsRejected() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 24, "test-issuer");
        String token = jwtUtil.generateToken(1L, "admin", "ADMIN");

        JwtUtil other = new JwtUtil(SECRET + "Other", 24, "test-issuer");

        assertThrows(JwtException.class, () -> other.parseToken(token));
    }
}
