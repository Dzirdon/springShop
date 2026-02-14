package com.example.demo.Controllers;

import java.security.Principal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.CartResponseDTO;
import com.example.demo.Entity.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.Service.CartService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Корзина", description = "Управление покупками текущего пользователя")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final UserRepository userRepository;

    @PostMapping("/add")
    @Operation(summary = "Добавить товар в корзину")
    public void addToCart(@RequestParam Long productId, @RequestParam int quantity, Principal principal) {
        // Principal — это объект из Spring Security, содержащий username из JWT
        User user = userRepository.findByUsername(principal.getName()).orElseThrow();
        cartService.addToCart(user, productId, quantity);
    }

    @GetMapping
    @Operation(summary = "Просмотреть мою корзину")
    public CartResponseDTO getCart(Principal principal) {
        User user = userRepository.findByUsername(principal.getName()).orElseThrow();
        return cartService.getMyCart(user);
    }
}