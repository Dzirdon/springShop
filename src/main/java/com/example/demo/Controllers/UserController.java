package com.example.demo.Controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.CreateUserDto;
import com.example.demo.DTO.UserResponceDTO;
import com.example.demo.DTO.changeRoleDTO;
import com.example.demo.Entity.User;
import com.example.demo.Service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Пользователи", description = "Управление профилями и ролями (только для Администраторов)")
public class UserController {
    private final UserService userService;


    @Operation(summary = "Список всех пользователей", description = "Позволяет увидеть всех зарегистрированных клиентов")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    // Этот метод будет доступен (мы настроили SecurityConfig на permitAll() для остальных запросов)
    public List<UserResponceDTO> getAllUsers() {
        return userService.findAllUsers();
    }

    @PostMapping
    public User createUser(@RequestBody CreateUserDto user) {
        return userService.register(user);
    }

    @Operation(
        summary = "Изменить роль пользователя", 
        description = "Позволяет администратору повысить пользователя до ADMIN или понизить до USER"
    )
    @PutMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public User putMethodName(
        @Parameter(description = "ID пользователя, роль которого нужно изменить", example = "1")
        @PathVariable Long userId,         
        @RequestBody changeRoleDTO dto) {
       return userService.changeRole(dto, userId);        
         
    }

    @Operation(summary = "Получить данные пользователя по ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponceDTO getUserById(@PathVariable Long id) {
        return userService.findById(id);                
    }

    @Operation(summary = "Удалить пользователя")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}
