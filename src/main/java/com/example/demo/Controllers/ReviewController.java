package com.example.demo.Controllers;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.ReviewRequestDTO;
import com.example.demo.DTO.ReviewResponseDTO;
import com.example.demo.Entity.User;
import com.example.demo.Repository.UserRepository;
import com.example.demo.Service.ReviewService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products/{productId}/reviews")
@RequiredArgsConstructor
@Tag(name= "Отзывы", description = "Управление Отзывами")
public class ReviewController {
    private final ReviewService reviewService;
    private final UserRepository userRepository;

    @PostMapping
    @Operation(summary = "Оставить отзыв к товару")
    public ResponseEntity<ReviewResponseDTO> createReview(
            Principal principal,
            @PathVariable Long productId,
            @Valid @RequestBody ReviewRequestDTO dto) {
    User user = userRepository.findByUsername(principal.getName()).orElseThrow();

        
        return ResponseEntity.ok(reviewService.addReview(user, productId, dto));
    }

    @GetMapping
    @Operation(summary = "Получить все отзывы товара")
    public ResponseEntity<List<ReviewResponseDTO>> getReviewsByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(reviewService.getReviewsByProduct(productId));
    }

}
