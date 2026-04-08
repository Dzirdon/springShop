package com.example.demo.Service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.DTO.OrderItemDTO;
import com.example.demo.DTO.OrderResponseDTO;
import com.example.demo.Entity.CartItem;
import com.example.demo.Entity.Order;
import com.example.demo.Entity.OrderItem;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.User;
import com.example.demo.Repository.CartItemRepository;
import com.example.demo.Repository.OrderRepository;
import com.example.demo.Repository.ProductRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import java.util.stream.Collectors; // если используете .collect(Collectors.toList())

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    @Transactional
    public Order checkout(User user) {
        // 1. Получаем айтемы корзины
        List<CartItem> cartItems = cartItemRepository.findByUserId(user.getId());
        if (cartItems.isEmpty()) throw new RuntimeException("Корзина пуста");

        // 2. Создаем объект заказа (пока без списка, чтобы получить ID после save)
        Order order = Order.builder()
                .user(user)
                .status("PAID")
                .totalPrice(0.0) // Обновим позже
                .items(new ArrayList<>()) 
                .build();

        double total = 0;

        // 3. Переносим товары из корзины в заказ
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            // Создаем запись в истории заказа (OrderItem)
            OrderItem orderItem = OrderItem.builder()
                    .order(order) // Привязываем к текущему заказу
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .priceAtPurchase(product.getPrice()) // Фиксируем цену на момент покупки!
                    .build();

            order.getItems().add(orderItem);
            total += product.getPrice() * cartItem.getQuantity();
        }

        // 4. Устанавливаем итоговую сумму и сохраняем всё разом
        order.setTotalPrice(total);
        Order savedOrder = orderRepository.save(order); 

        // 5. Очищаем корзину
        cartItemRepository.deleteAll(cartItems);

        return savedOrder;
    }

    public List<Order> getUserOrderHistory(User user) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    public OrderResponseDTO convertToOrderDto(Order order) {
    return OrderResponseDTO.builder()
            .id(order.getId())
            .totalPrice(order.getTotalPrice())
            .status(order.getStatus())
            .createdAt(order.getCreatedAt())
            .items(order.getItems().stream()
                .map(item -> {
                    OrderItemDTO dto = OrderItemDTO.builder() // Явное создание
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .priceAtPurchase(item.getPriceAtPurchase())
                        .quantity(item.getQuantity())
                        .build();
                    return dto;
                })
                .toList())                  
            .build();
}

}