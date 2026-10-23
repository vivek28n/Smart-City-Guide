package com.smartcityguide.service;

import com.smartcityguide.entity.Place;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PlaceService {
    Page<Place> findWithFilters(Long cityId, Long categoryId, String query, Pageable pageable);
    Place findById(Long id);
    List<Place> findFeaturedPlaces();
    List<Place> findFeaturedByCity(Long cityId);
    Place save(Place place);
    void delete(Long id);
    long count();
    void updateRating(Long placeId);
}
