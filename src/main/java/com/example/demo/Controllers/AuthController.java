package com.example.demo.Controllers;

import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.LoginDto;
import com.example.demo.Entity.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.Service.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Авторизация", description = "Методы для входа в систему и получения JWT-токена")

public class AuthController {

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;
    private final UserRepository userRepo;


    @PostMapping("/login")
        @Operation(
        summary = "Вход в систему", 
        description = "Принимает логин и пароль, возвращает JWT-токен в случае успеха"
    )
    public Map<String, String> login(@RequestBody LoginDto request) {
        String username = request.getUsername();
        String rawPassword = request.getPassword();

        User user = userRepo.findByUsername(username)
            .orElseThrow(()-> new RuntimeException("Пользователь не найден"));

        if(passwordEncoder.matches(rawPassword, user.getPassword())) {
            String token = jwtService.generateToken(user);
            return Map.of(
            "token", token,
            "User", user.getUsername(),
            "role", user.getRole().name()
            );
        }

      
        
        throw new RuntimeException("Неверные учетные данные");
    }
}