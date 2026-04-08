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
import com.example.demo.Repository.ProductRepository;

import lombok.AllArgsConstructor;
@AllArgsConstructor
@Service
public class CartService {
     private final CartItemRepository cartRepository;
     private final ProductRepository productRepository;
    private final ProductService productService;

public void addToCart(User user, Long productId, int quantity) {
    // 1. Получаем продукт один раз. В нем уже есть актуальный stockQuantity.
    Product product = productService.findById(productId);
    
    // 2. Ищем товар в корзине
    Optional<CartItem> existingItem = cartRepository.findByUserAndProduct(user, product);

    int currentInCart = existingItem.map(CartItem::getQuantity).orElse(0);
    int totalRequested = currentInCart + quantity;

    // 3. Единая проверка остатков
    if (totalRequested > product.getStockQuantity()) {
        throw new RuntimeException("На складе осталось только " + product.getStockQuantity() + " " + product.getName());
    }

    // 4. Логика обновления или создания
    if (existingItem.isPresent()) {
        CartItem item = existingItem.get();
        item.setQuantity(totalRequested);
        cartRepository.save(item);
    } else {
        CartItem newItem = CartItem.builder()
                .user(user)
                .product(product)
                .quantity(quantity)
                .build();
        cartRepository.save(newItem);
    }

    product.setStockQuantity(product.getStockQuantity()-1);
    productRepository.save(product);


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

    public void removeFromCart(User user, Long productId) {
        // 1. Ищем товар в корзине конкретного пользователя
        Product product = productService.findById(productId);
        Optional<CartItem> existingItem = cartRepository.findByUserAndProduct(user, product);

        // 2. Если товар найден — удаляем его
        if (existingItem.isPresent()) {
            cartRepository.delete(existingItem.get());
            product.setStockQuantity(product.getStockQuantity()+ existingItem.get().getQuantity());
            productRepository.save(product);
        } else {
            // Опционально: можно выбросить исключение, если товара нет в корзине
            throw new RuntimeException("Товар не найден в корзине");
        }
    }

    public void decreaseQuantity(User user, Long productId) {
        Product product = productService.findById(productId);
        CartItem item = cartRepository.findByUserAndProduct(user, product)
                .orElseThrow(() -> new RuntimeException("Товар не в корзине"));

        if (item.getQuantity() > 1) {
            // Уменьшаем количество на 1
            item.setQuantity(item.getQuantity() - 1);
            cartRepository.save(item);

        } else {
            // Если была 1 штука — удаляем запись совсем
            cartRepository.delete(item);

        }   product.setStockQuantity(product.getStockQuantity()+1);
            productRepository.save(product);
    }

}
