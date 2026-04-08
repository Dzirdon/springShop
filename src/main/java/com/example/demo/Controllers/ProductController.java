package com.example.demo.Controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.ProductResponseDTO;
import com.example.demo.Entity.Product;
import com.example.demo.Service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;


import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Продукты", description = "Управление витриной магазина")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "Получить список товаров", description = "Доступно всем пользователям")
    @GetMapping
    public Page<ProductResponseDTO> getAllProduct(@PageableDefault(size = 12, sort = "id") @ParameterObject Pageable pageable, Authentication authentication) {
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equalsIgnoreCase("ROLE_ADMIN") 
                        || a.getAuthority().equalsIgnoreCase("ADMIN"));

        if (isAdmin) {
            return productService.findAll(pageable).map(productService::convertToProductDto);
        }
        return productService.findAllActive(pageable).map(productService::convertToProductDto);
    } 

    @Operation(summary = "Найти товар по ID")
    @GetMapping("/{id}")
    public ProductResponseDTO getProductById(@PathVariable Long id) {
        return productService.convertToProductDto(productService.findById(id));
    }

    @Operation(summary = "Добавить новый товар", description = "Только для администраторов")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponseDTO createProduct(@RequestBody Product product) {
        return productService.convertToProductDto(productService.save(product));
    }

    @Operation(summary = "Удалить товар")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteById(id);
    }

    @Operation(summary = "Обновить данные товара")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponseDTO updateProduct(@PathVariable Long id, @RequestBody Product product) {
        return productService.convertToProductDto(productService.update(id, product));
    }

    @Operation(summary = "Добавить количество товара")
    @PutMapping("increaceQuantity/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponseDTO increaceQuantity(@PathVariable Long id, @RequestBody Integer quantity) {
        return productService.convertToProductDto(productService.increaceQuantity(id, quantity));
    }

    @Operation(summary = "Уменьшить количество товара")
    @PutMapping("decareaceQuantity/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponseDTO decreaceQuantity(@PathVariable Long id, @RequestBody Integer quantity) {
        return productService.convertToProductDto(productService.decreaceQuantity(id, quantity));
    }

    @Operation(summary = "Переключить статус активности товара", description = "Доступно только админу")
    @PatchMapping("/{id}/toggle-active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponseDTO> toggleActive(@PathVariable Long id) {
        Product updatedProduct = productService.toggleProductActive(id);
        return ResponseEntity.ok(productService.convertToProductDto(updatedProduct));
    }
}
