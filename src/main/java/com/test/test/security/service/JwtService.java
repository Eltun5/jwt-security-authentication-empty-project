package com.test.test.security.service;

import com.test.test.exception.JwtException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {
    private final RedisService redisService;

    @Value("${jwt.access-token-expire-time}")
    private Long accessTokenExpireTime;

    @Value("${jwt.refresh-token-expire-time}")
    private Long refreshTokenExpireTime;

    @Value("${jwt.secretKey}")
    private String secretKey;

    public String generateRefreshToken(String username) {
        String refreshToken = UUID.randomUUID().toString();
        redisService.saveContent("refresh_token_", refreshToken, username, refreshTokenExpireTime);
        return refreshToken;
    }

    public String generateAccessToken(String username) {
        return Jwts.builder().
                subject(username).
                issuedAt(new Date(System.currentTimeMillis())).
                expiration(new Date(System.currentTimeMillis() + accessTokenExpireTime)).
                signWith(getSecretKey(secretKey)).
                compact();
    }

    private SecretKey getSecretKey(String secretKey) {
        byte[] decode = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(decode);
    }

    public boolean isValidToken(String token) {
        try {
            return extractClaims(token).
                    getExpiration().
                    after(new Date(System.currentTimeMillis()));
        } catch (Exception e) {
            return false;
        }
    }

    public String extractSubject(String token) {
        return extractClaims(token).getSubject();
    }

    private Claims extractClaims(String token) {
        try {
            return Jwts.
                    parser().
                    verifyWith(getSecretKey(secretKey)).
                    build().
                    parseSignedClaims(token).
                    getPayload();
        } catch (Exception e) {
            throw new JwtException("Token is wrong!!!");
        }
    }
}