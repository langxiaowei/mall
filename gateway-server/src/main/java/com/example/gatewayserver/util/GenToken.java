package com.example.gatewayserver.util;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class GenToken {
    public static void main(String[] args) {
        String secret = "change-me-please-32-bytes-minimum-xxx-2025"; // 与 yml 完全一致
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

        String token = Jwts.builder()
                .claim("userId", "1")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 3600_000)) // 1小时
                .signWith(Keys.hmacShaKeyFor(keyBytes), SignatureAlgorithm.HS256)
                .compact();

        System.out.println(token);
    }
}