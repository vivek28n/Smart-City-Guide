package com.smartcityguide.service;

import com.smartcityguide.dto.ReviewRequest;
import com.smartcityguide.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReviewService {
    Review addReview(ReviewRequest request, String username);
    void deleteReview(Long reviewId, String username, boolean isAdmin);
    Page<Review> findByPlace(Long placeId, Pageable pageable);
    List<Review> findByUser(String username);
    Page<Review> findAll(Pageable pageable);
    boolean hasReviewed(Long placeId, String username);
    long count();
}
