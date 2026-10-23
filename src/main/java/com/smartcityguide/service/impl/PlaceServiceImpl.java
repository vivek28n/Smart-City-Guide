package com.smartcityguide.service.impl;

import com.smartcityguide.entity.Place;
import com.smartcityguide.exception.ResourceNotFoundException;
import com.smartcityguide.repository.PlaceRepository;
import com.smartcityguide.repository.ReviewRepository;
import com.smartcityguide.service.PlaceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PlaceServiceImpl implements PlaceService {

    private final PlaceRepository placeRepository;
    private final ReviewRepository reviewRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<Place> findWithFilters(Long cityId, Long categoryId, String query, Pageable pageable) {
        String q = (query == null || query.isBlank()) ? null : query.trim();
        Long cId = (cityId != null && cityId == 0) ? null : cityId;
        Long catId = (categoryId != null && categoryId == 0) ? null : categoryId;
        return placeRepository.findWithFilters(cId, catId, q, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Place findById(Long id) {
        return placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Place> findFeaturedPlaces() {
        return placeRepository.findTop8ByActiveTrueAndFeaturedTrueOrderByAverageRatingDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Place> findFeaturedByCity(Long cityId) {
        return placeRepository.findByCityIdAndActiveTrueAndFeaturedTrue(cityId);
    }

    @Override
    @Transactional
    public Place save(Place place) {
        Place saved = placeRepository.save(place);
        log.info("Place saved: {}", saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Place place = placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place", id));
        place.setActive(false);
        placeRepository.save(place);
        log.info("Place soft-deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return placeRepository.countActivePlaces();
    }

    @Override
    @Transactional
    public void updateRating(Long placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place", placeId));

        Double avg = reviewRepository.findAverageRatingByPlaceId(placeId);
        long count = reviewRepository.countApprovedByPlaceId(placeId);

        place.setAverageRating(avg != null
                ? BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        place.setReviewCount((int) count);
        placeRepository.save(place);
    }
}
