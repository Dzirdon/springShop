package com.example.demo.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.demo.Entity.Product;
import com.example.demo.Repository.ProductRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {


    private final ProductRepository productRepository;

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
    public Product update(Long id, Product details) {
        Product existingProduct = findById(id);
        
        // Обновляем поля
        existingProduct.setName(details.getName());
        existingProduct.setDescription(details.getDescription());
        existingProduct.setPrice(details.getPrice());
        existingProduct.setStockQuantity(details.getStockQuantity());

        return productRepository.save(existingProduct);
    }

}
