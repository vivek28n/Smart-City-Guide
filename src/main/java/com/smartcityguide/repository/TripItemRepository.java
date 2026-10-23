package com.smartcityguide.repository;

import com.smartcityguide.entity.TripItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripItemRepository extends JpaRepository<TripItem, Long> {
    List<TripItem> findByTripIdOrderByDayNumberAscVisitOrderAsc(Long tripId);
    void deleteByTripIdAndPlaceId(Long tripId, Long placeId);
    boolean existsByTripIdAndPlaceId(Long tripId, Long placeId);
}
