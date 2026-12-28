package com.proj.Facebook.security;


import com.proj.Facebook.security.jwt.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

@SpringBootTest
public class JwtServiceTest {
    @Autowired
    private JwtService service;
    @Value("${jwt.secret}")
    private String secret;

    @Test
    void extractTrueUsernameTest() {
        String token = service.generateToken("bahaa");
        String username = service.extractUsername(token);
        Assertions.assertEquals("bahaa", username);
    }

    @Test
    void validTokenTest() {
        String token = service.generateToken("bahaa");
        Assertions.assertTrue(service.isTokenValid(token, "bahaa"));
    }

    @Test
    void invalidUsernameTest() {
        String token = service.generateToken("bahaa");
        Assertions.assertFalse(service.isTokenValid(token, "bahaa1"));
    }

    @Test
    void generateTokenTest() {
        String token = service.generateToken("bahaa");
        Assertions.assertNotNull(token);
        Assertions.assertFalse(token.isBlank());
    }

    @Test
    void malformedTokenTest() {
        Assertions.assertThrows(MalformedJwtException.class, () -> service.extractUsername("Invalid-Token"));
    }

    @Test
    void expiredTokenTest() {
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));

        Date now = new Date();

        String expiredToken = Jwts.builder()
                .subject("bahaa")
                .issuedAt(new Date(now.getTime() - 10_000))
                .expiration(new Date(now.getTime() - 1_000))
                .signWith(key)
                .compact();
        Assertions.assertThrows(ExpiredJwtException.class, () -> service.extractUsername(expiredToken));

    }

    @Test
    void InvalidSignatureTest() {
        String token = service.generateToken("bahaa");

        String anotherSecret = Base64.getEncoder().encodeToString("01234567890123456789012345678901".getBytes(StandardCharsets.UTF_8));

        JwtService anotherService = new JwtService(anotherSecret);

        Assertions.assertThrows(SignatureException.class, () -> anotherService.extractUsername(token));
    }
}
