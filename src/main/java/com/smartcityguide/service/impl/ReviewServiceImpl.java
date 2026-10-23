package com.smartcityguide.service.impl;

import com.smartcityguide.dto.ReviewRequest;
import com.smartcityguide.entity.Place;
import com.smartcityguide.entity.Review;
import com.smartcityguide.entity.User;
import com.smartcityguide.exception.DuplicateResourceException;
import com.smartcityguide.exception.ResourceNotFoundException;
import com.smartcityguide.exception.UnauthorizedActionException;
import com.smartcityguide.repository.PlaceRepository;
import com.smartcityguide.repository.ReviewRepository;
import com.smartcityguide.repository.UserRepository;
import com.smartcityguide.service.PlaceService;
import com.smartcityguide.service.ReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final PlaceService placeService;

    @Override
    @Transactional
    public Review addReview(ReviewRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        Place place = placeRepository.findById(request.getPlaceId())
                .orElseThrow(() -> new ResourceNotFoundException("Place", request.getPlaceId()));

        if (reviewRepository.existsByUserIdAndPlaceId(user.getId(), place.getId())) {
            throw new DuplicateResourceException("You have already reviewed this place");
        }

        Review review = Review.builder()
                .user(user)
                .place(place)
                .rating(request.getRating())
                .comment(request.getComment())
                .approved(true)
                .build();

        Review saved = reviewRepository.save(review);
        placeService.updateRating(place.getId());
        log.info("Review added by {} for place {}", username, place.getName());
        return saved;
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId, String username, boolean isAdmin) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", reviewId));

        if (!isAdmin && !review.getUser().getUsername().equals(username)) {
            throw new UnauthorizedActionException("You can only delete your own reviews");
        }

        Long placeId = review.getPlace().getId();
        reviewRepository.delete(review);
        placeService.updateRating(placeId);
        log.info("Review {} deleted by {}", reviewId, username);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Review> findByPlace(Long placeId, Pageable pageable) {
        return reviewRepository.findByPlaceIdAndApprovedTrueOrderByCreatedAtDesc(placeId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> findByUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return reviewRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Review> findAll(Pageable pageable) {
        return reviewRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasReviewed(Long placeId, String username) {
        return userRepository.findByUsername(username)
                .map(u -> reviewRepository.existsByUserIdAndPlaceId(u.getId(), placeId))
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return reviewRepository.count();
    }
}
