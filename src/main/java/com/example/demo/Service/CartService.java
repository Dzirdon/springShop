package com.example.demo.Service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.DTO.CartResponseDTO;
import com.example.demo.DTO.CartResponseDTO.CartItemDTO;
import com.example.demo.Entity.CartItem;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.User;
import com.example.demo.Repository.CartItemRepository;

import lombok.AllArgsConstructor;
@AllArgsConstructor
@Service
public class CartService {
     private final CartItemRepository cartRepository;
    private final ProductService productService;

    public void addToCart(User user, Long productId, int quantity) {
    Product product = productService.findById(productId);
        
        // Ищем, нет ли уже этого товара у этого юзера
        Optional<CartItem> existingItem = cartRepository.findByUserAndProduct(user, product);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartRepository.save(item);
        } else {
            CartItem newItem = CartItem.builder()
                    .user(user)
                    .product(product)
                    .quantity(quantity)
                    .build();
            cartRepository.save(newItem);
        }
    }

    public CartResponseDTO getMyCart(User user) {
    List<CartItem> items = cartRepository.findByUserId(user.getId());

    List<CartItemDTO> itemDtos = items.stream()
        .map(item -> CartResponseDTO.CartItemDTO.builder()
            .productId(item.getProduct().getId())
            .productName(item.getProduct().getName())
            .price(item.getProduct().getPrice())
            .quantity(item.getQuantity())
            .subTotal(item.getProduct().getPrice() * item.getQuantity())
            .build())
        .toList();

    Double total = itemDtos.stream()
        .mapToDouble(CartResponseDTO.CartItemDTO::getSubTotal)
        .sum();

    return CartResponseDTO.builder()
        .items(itemDtos)
        .totalSum(total)
        .build();
    }   
    public void clearUserCart(User user) {
        List<CartItem> items = cartRepository.findByUserId(user.getId());
        cartRepository.deleteAll(items);
    }

}
