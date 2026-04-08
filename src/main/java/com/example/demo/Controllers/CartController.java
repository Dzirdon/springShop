package com.example.demo.Controllers;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    @DeleteMapping("/remove/{productId}")
    @Operation(summary = "Удалить товар из корзины")
    public ResponseEntity<Object> deleteProductFromCart(Principal principal, @RequestParam Long productId ) {
        User user = userRepository.findByUsername(principal.getName()).orElseThrow();
        cartService.removeFromCart(user, productId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/decrease/{productId}")
    @Operation(summary = "Удалить 1 позицию товара из корзины")
    public ResponseEntity<CartResponseDTO> decreaseQuantity(Principal  principal, @PathVariable Long productId) {
        User user = userRepository.findByUsername(principal.getName()).orElseThrow();
        cartService.decreaseQuantity(user, productId);
        // Возвращаем обновленную корзину, чтобы фронтенд сразу обновил UI
        return ResponseEntity.ok(cartService.getMyCart(user));
    }
}