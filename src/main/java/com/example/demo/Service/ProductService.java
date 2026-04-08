package com.example.demo.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.demo.DTO.ProductResponseDTO;
import com.example.demo.DTO.ReviewResponseDTO;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.Review;
import com.example.demo.Repository.ProductRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {


    private final ProductRepository productRepository;

    // Для пользователей: только активные товары
    public Page<Product> findAllActive(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable);
    }

    // Для админа: абсолютно все товары (включая архивные)
    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(()-> new RuntimeException("Товар с id" + id + "не найден"));
    }

    @Transactional
    public Product save(Product product){
        return productRepository.save(product);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Нельзя удалить: товар не найден");
        }
        productRepository.deleteById(id);
    }

    @Transactional
    public Product toggleProductActive(Long id) {
        // Находим товар, игнорируя @Where (если ты его используешь)
        // Если @Where мешает найти товар, используй нативный запрос или EntityManager
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));
        
        product.setActive(!product.getActive()); // Меняем true на false и наоборот
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, Product details) {
        Product existingProduct = findById(id);
        
        // Обновляем поля
        existingProduct.setName(details.getName());
        existingProduct.setDescription(details.getDescription());
        existingProduct.setPrice(details.getPrice());
        existingProduct.setStockQuantity(details.getStockQuantity());

        return productRepository.save(existingProduct);
    }

    @Transactional
    public Product increaceQuantity(Long id, Integer quantity) {
        Product existingProduct = findById(id);

        existingProduct.setStockQuantity(existingProduct.getStockQuantity()+ quantity);
        return productRepository.save(existingProduct);

    }
    @Transactional
    public Product decreaceQuantity(Long id, Integer quantity) {
        Product existingProduct = findById(id);

        existingProduct.setStockQuantity(existingProduct.getStockQuantity()- quantity);
        return productRepository.save(existingProduct);

    }

    public ProductResponseDTO convertToProductDto(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .active(product.getActive())
                .reviews(product.getReviews().stream()
                        .map(this::convertToReviewDto) // Используем ваш метод для отзывов
                        .toList())
                .build();
    }

    private ReviewResponseDTO convertToReviewDto(Review review) {
        return ReviewResponseDTO.builder()
                .id(review.getId())
                .comment(review.getComment())
                .rating(review.getRating())
                .authorName(review.getUser().getUsername())
                .createdAt(review.getCreatedAt())
                .build();
    }

}
