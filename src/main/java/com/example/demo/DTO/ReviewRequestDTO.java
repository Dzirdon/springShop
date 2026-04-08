package com.example.demo.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReviewRequestDTO {
    @NotBlank(message = "Комментарий не может быть пустым")
    private String comment;

    @Min(1) @Max(5)
    private Integer rating;
}