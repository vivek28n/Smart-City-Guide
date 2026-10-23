package com.smartcityguide.repository;

import com.smartcityguide.entity.Place;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaceRepository extends JpaRepository<Place, Long> {

    Page<Place> findByCityIdAndActiveTrue(Long cityId, Pageable pageable);

    Page<Place> findByCategoryIdAndActiveTrue(Long categoryId, Pageable pageable);

    Page<Place> findByCityIdAndCategoryIdAndActiveTrue(Long cityId, Long categoryId, Pageable pageable);

    @Query("SELECT p FROM Place p WHERE p.active = true AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.address) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Place> searchPlaces(@Param("query") String query, Pageable pageable);

    @Query("SELECT p FROM Place p WHERE p.active = true AND " +
           "(:cityId IS NULL OR p.city.id = :cityId) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:query IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Place> findWithFilters(@Param("cityId") Long cityId,
                                @Param("categoryId") Long categoryId,
                                @Param("query") String query,
                                Pageable pageable);

    List<Place> findByCityIdAndActiveTrueAndFeaturedTrue(Long cityId);

    List<Place> findTop8ByActiveTrueAndFeaturedTrueOrderByAverageRatingDesc();

    @Query("SELECT COUNT(p) FROM Place p WHERE p.active = true")
    long countActivePlaces();
}
