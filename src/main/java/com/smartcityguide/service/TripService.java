package com.smartcityguide.service;

import com.smartcityguide.dto.TripRequest;
import com.smartcityguide.entity.Trip;
import java.util.List;

public interface TripService {
    Trip createTrip(TripRequest request, String username);
    Trip findByIdForUser(Long id, String username);
    List<Trip> getUserTrips(String username);
    Trip addPlace(Long tripId, Long placeId, int dayNumber, String username);
    void removePlace(Long tripId, Long placeId, String username);
    void deleteTrip(Long id, String username);
    long count();
}
