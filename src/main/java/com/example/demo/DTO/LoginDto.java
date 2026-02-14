package com.example.demo.DTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Данные для входа в систему")
public class LoginDto {
    
    @Schema(example = "Alex")
    private String username;
    
    @Schema(example = "qwerty1234")
    private String password;
}
