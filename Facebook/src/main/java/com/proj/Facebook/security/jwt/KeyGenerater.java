package com.proj.Facebook.security.jwt;

import io.jsonwebtoken.Jwts;

import java.util.Base64;

public class KeyGenerater {
    public static void main(String[] args) {
        var key = Jwts.SIG.HS256.key().build();
        System.out.println(Base64.getEncoder().encodeToString(key.getEncoded()));
    }
}
