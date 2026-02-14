package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import lombok.RequiredArgsConstructor;

@EnableWebSecurity // Добавь эту аннотацию, если её нет
@RequiredArgsConstructor
@Configuration
@EnableMethodSecurity

public class SecurityConfig {
        private final JwtFilter jwtFilter;


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Самый надежный алгоритм на 2026 год
    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            // Отключаем фреймы для H2 консоли (если еще нужна)
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))            
                .authorizeHttpRequests(auth -> auth
                    // Используем прямое указание строк
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/v3/api-docs/**").permitAll()
                    .requestMatchers("/swagger-ui/**").permitAll()
                    .requestMatchers("/swagger-ui.html").permitAll()
                    .requestMatchers("/api/users/**").permitAll()
                    .requestMatchers("/api/tasks/**").hasAnyRole( "ADMIN") 
                    .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll() 
                    .requestMatchers("/api/products/**").hasRole("ADMIN") 
                    .requestMatchers("/api/cart/**").authenticated()
                    .anyRequest().authenticated()

                            
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Добавляем твой фильтр
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

}
