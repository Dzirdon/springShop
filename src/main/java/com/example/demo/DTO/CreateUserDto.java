package com.example.demo.DTO;


import com.example.demo.Enums.Role;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@Data
@NoArgsConstructor
public class CreateUserDto {    

    @Schema(description = "Имя пользователя", example = "Alex")
    @NotBlank
    private String username;
    @Schema(description = "пароль", example = "qwerty1234")
    @NotBlank
    private String password;
    @Schema(description = "Емаил", example = "sdf@mail.ru")
    private String email;
    @Schema(description = "роль", example = "USER")
    private Role role;

}
