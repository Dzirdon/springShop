package com.example.demo.DTO;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponceDTO {
    private Long id;
    private String username;
    private String email;
    private String role;
    private List<ReviewResponseDTO> reviews;
}
