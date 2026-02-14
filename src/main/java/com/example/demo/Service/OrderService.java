package com.example.demo.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.CartItem;
import com.example.demo.Entity.Order;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.User;
import com.example.demo.Repository.CartItemRepository;
import com.example.demo.Repository.OrderRepository;
import com.example.demo.Repository.ProductRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    @Transactional
    public Order checkout(User user) {
        // 1. Получаем корзину юзера
        List<CartItem> cartItems = cartItemRepository.findByUserId(user.getId());
        if (cartItems.isEmpty()) throw new RuntimeException("Корзина пуста");

        // 2. Считаем сумму и проверяем склад
        double total = 0;
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException("Недостаточно товара: " + product.getName());
            }
            // Уменьшаем остаток
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
            total += product.getPrice() * item.getQuantity();
        }

        // 3. Создаем заказ
        Order order = Order.builder()
                .user(user)
                .totalPrice(total)
                .status("PAID")
                .build();
        
        Order savedOrder = orderRepository.save(order);

        // 4. Очищаем корзину
        cartService.clearUserCart(user);

        return savedOrder;
    }

    public List<Order> getUserOrderHistory(User user) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }
}