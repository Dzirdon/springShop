package com.example.demo.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDTO {
    private Long id;
    private Long productId;     // Только ID
    private String productName; // Имя для отображения
    private Double priceAtPurchase; // Цена на момент покупки
    private Integer quantity;
}
