package com.example.demo.Entity;


import java.util.ArrayList;
import java.util.List;

import com.example.demo.Enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "users") // "user" — зарезервированное слово в SQL, лучше "users"
@Tag(name = "Пользователь")
@Getter
@Setter
@ToString(exclude = {"reviews"})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Уникальный идентификатор", example = "1")
    private Long id;
    @Schema(description = "Имя пользователя (логин)", example = "ivan_ivanov")
    private String username;
    @Size(min = 3, max = 100, message = "Длина должна быть от 3 до 100 символов")
    @NotBlank()
     @JsonIgnore
    private String password; // Здесь будет храниться ХЭШ (длинная абракадабра)

    @Schema(description = "Электронная почта", example = "ivan@mail.ru")
    private String email;

    @Enumerated(EnumType.STRING)
    @Schema(description = "Роль в системе", example = "USER")
    
    private Role role;

    @JsonIgnore // Скрываем список заказов из общей схемы пользователя, чтобы не загромождать
    @OneToMany(mappedBy = "user")
    private List<Order> orders;
    @Builder.Default // Позволяет билдеру использовать new ArrayList()
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>(); // Список отзывов этого

}
