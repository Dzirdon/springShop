package com.example.demo.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "orders")
@Getter // Заменили @Data
@Setter // Заменили @Data
@Builder
@ToString(exclude = "items") // Важно!
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Schema(description = "Общая сумма заказа", example = "12500.50")
    private Double totalPrice;
    
    @Schema(description = "Статус заказа", example = "PAID")
    private String status; // Например: NEW, PAID, DELIVERED

    private LocalDateTime createdAt;

    // Связь с позициями заказа. 
    // cascade = ALL значит, что при сохранении заказа сохранятся и все его позиции.
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;

    // Автоматическая установка даты перед сохранением в БД
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}