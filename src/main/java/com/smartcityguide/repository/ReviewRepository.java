package com.smartcityguide.repository;

import com.smartcityguide.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByPlaceIdAndApprovedTrueOrderByCreatedAtDesc(Long placeId, Pageable pageable);

    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Review> findByUserIdAndPlaceId(Long userId, Long placeId);

    boolean existsByUserIdAndPlaceId(Long userId, Long placeId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.place.id = :placeId AND r.approved = true")
    Double findAverageRatingByPlaceId(@Param("placeId") Long placeId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.place.id = :placeId AND r.approved = true")
    long countApprovedByPlaceId(@Param("placeId") Long placeId);

    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<Review> findByApprovedFalse();
}
