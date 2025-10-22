package com.finalproject.finalapp.security;

import com.finalproject.finalapp.service.UserDetailsServiceImpl; // Используем правильный путь к сервису
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Фильтр для обработки JWT-токенов в каждом запросе.
 * Извлекает токен, проверяет его и устанавливает аутентификацию в Spring Security Context.
 */
@Component("jwtAuthenticationFilter") // Указываем имя, чтобы избежать конфликтов при инъекции
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username; // В JWT обычно хранится email или username

        // 1. Проверяем наличие и формат заголовка
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Извлекаем токен и имя пользователя (или email)
        jwt = authHeader.substring(7);
        // Предполагаем, что jwtUtil.extractUsername() извлекает email, как в вашей второй версии
        username = jwtUtil.extractUsername(jwt);

        // 3. Если имя пользователя найдено и контекст аутентификации пуст
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Загружаем детали пользователя
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 4. Проверяем валидность токена
            if (jwtUtil.validateToken(jwt, userDetails)) {

                // Создаем токен аутентификации Spring Security
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                // Добавляем детали запроса
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 5. Устанавливаем аутентификацию в Security Context
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Передаем запрос дальше по цепочке фильтров
        filterChain.doFilter(request, response);
    }
}