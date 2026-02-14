package com.example.demo.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.DTO.CreateUserDto;
import com.example.demo.Entity.User;
import com.example.demo.Enums.Role;
import com.example.demo.Repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {


    @Mock
    private UserRepository userRepository; // "Поддельный" репозиторий

    @Mock
    private PasswordEncoder passwordEncoder; // "Поддельный" кодировщик

    @InjectMocks
    private UserService userService; // Сервис, в который Mockito вставит наши "подделки"

    @Test
    void register_ShouldSaveUserWithHashedPasswordAndDefaultRole() {
        CreateUserDto dto = new CreateUserDto();
        dto.setUsername("test-user");
        dto.setPassword("raw-password");
        when(passwordEncoder.encode("raw-password")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0)); 
        
        User result = userService.register(dto);

        assertNotNull(result);
        assertEquals("test-user", result.getUsername());
        assertEquals("hashed-password", result.getPassword());
        assertEquals(Role.USER, result.getRole());

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_ShouldThrowException_WhenUserAlredyExists() {
        CreateUserDto dto = new CreateUserDto();
        dto.setUsername("existing-user");

        when(userRepository.existsByUsername("existing-user")).thenReturn(true);
        RuntimeException exception = assertThrows(RuntimeException.class, ()->{
            userService.register(dto);
        });

        assertEquals("Пользователь с таким именем уже существует", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }
}
