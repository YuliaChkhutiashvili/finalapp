package com.finalproject.finalapp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Утилитарный класс для работы с JWT (JSON Web Tokens):
 * генерация, извлечение клеймов и валидация токенов.
 */
@Component
public class JwtUtil {

    // Секретный ключ из application.properties
    @Value("${jwt.secret}")
    private String secret;

    // Срок действия токена в миллисекундах из application.properties
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * Возвращает ключ для подписи токена.
     */
    private Key getSigningKey() {
        // Используем Jwts.SIG.HS256.key() для генерации ключа из секрета
        // Это соответствует Keys.hmacShaKeyFor(secret.getBytes())
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Извлекает имя пользователя (subject) из токена.
     * В данном случае subject обычно содержит username (или email).
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Извлекает дату истечения срока действия токена.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::