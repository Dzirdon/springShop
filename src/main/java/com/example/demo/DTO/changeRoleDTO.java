package com.example.demo.DTO;


import com.example.demo.Enums.Role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class changeRoleDTO {
    @Schema(description = "Новая роль пользователя", example = "ADMIN", allowableValues = {"USER", "ADMIN"})
    private Role role;
    
}
