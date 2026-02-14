package com.example.demo.DTO;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartResponseDTO {
    private List<CartItemDTO> items;
    private Double totalSum;

    @Data
    @Builder
    public static class CartItemDTO {
        private Long productId;
        private String productName;
        private Double price;
        private Integer quantity;
        private Double subTotal; // цена * количество
    }
}