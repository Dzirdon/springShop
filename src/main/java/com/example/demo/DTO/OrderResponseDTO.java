package com.example.demo.DTO;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDTO {
    private Long id;
    private Double totalPrice;
    private String status;
        private LocalDateTime createdAt; // <-- Убедитесь, что это поле есть
    private List<OrderItemDTO> items; // Внутри OrderItemDTO только productId и name
}
