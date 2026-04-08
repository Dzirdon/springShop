package com.example.demo.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.DTO.ReviewRequestDTO;
import com.example.demo.DTO.ReviewResponseDTO;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.Review;
import com.example.demo.Entity.User;
import com.example.demo.Repository.ReviewRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ProductService productService;

    @Transactional
    public ReviewResponseDTO addReview(User user, Long productId, ReviewRequestDTO dto) {
        Product product = productService.findById(productId);

        Review review = Review.builder()
                .comment(dto.getComment())
                .rating(dto.getRating())
                .user(user)
                .product(product)
                .build();

        Review savedReview = reviewRepository.save(review);
        return convertToDto(savedReview);
    }

    public List<ReviewResponseDTO> getReviewsByProduct(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }
    public List<ReviewResponseDTO> getReviews() {
        return reviewRepository.findAll().stream().map(this::convertToDto).toList();
    }

    private ReviewResponseDTO convertToDto(Review review) {
        return ReviewResponseDTO.builder()
                .id(review.getId())
                .comment(review.getComment())
                .rating(review.getRating())
                .authorName(review.getUser().getUsername())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
