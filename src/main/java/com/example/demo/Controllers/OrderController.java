package com.example.demo.Controllers;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.OrderResponseDTO;
import com.example.demo.Entity.Order;
import com.example.demo.Entity.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.Service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Заказы", description = "Оформление покупок")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final UserRepository userRepository;

    @PostMapping("/checkout")
    @Operation(summary = "Оформить заказ из корзины")
    public OrderResponseDTO createOrder(Principal principal) {
        User user = userRepository.findByUsername(principal.getName()).orElseThrow();
        // Сразу конвертируем результат оформления в DTO
        Order order = orderService.checkout(user);
        return orderService.convertToOrderDto(order);
    }

    @GetMapping("/my")
    @Operation(summary = "Моя история заказов", description = "Возвращает все заказы текущего пользователя")
    public List<OrderResponseDTO> getMyOrders(Principal principal) {
        User user = userRepository.findByUsername(principal.getName()).orElseThrow();
        List<Order> orders = orderService.getUserOrderHistory(user);
        
        // Превращаем список сущностей в список чистых DTO
        return orders.stream()
                .map(orderService::convertToOrderDto)
                .toList();
    }
}
