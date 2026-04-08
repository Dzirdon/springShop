package com.example.demo.Repository;

import java.util.Optional;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.Entity.CartItem;
import com.example.demo.Entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
        Product findByName(String name);
        // В ProductRepository
Page<Product> findByActiveTrue(Pageable pageable); // Для обычных юзеров
Page<Product> findAll(Pageable pageable); // Для админа (увидит всё)


}
