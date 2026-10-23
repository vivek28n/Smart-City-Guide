package com.smartcityguide.service.impl;

import com.smartcityguide.dto.TripRequest;
import com.smartcityguide.entity.*;
import com.smartcityguide.exception.ResourceNotFoundException;
import com.smartcityguide.exception.UnauthorizedActionException;
import com.smartcityguide.repository.*;
import com.smartcityguide.service.TripService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final TripItemRepository tripItemRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final CityRepository cityRepository;

    @Override
    @Transactional
    public Trip createTrip(TripRequest request, String username) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Trip trip = Trip.builder()
                .name(request.getName())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .budget(request.getBudget())
                .user(user)
                .build();

        if (request.getCityId() != null) {
            cityRepository.findById(request.getCityId())
                    .ifPresent(trip::setCity);
        }

        Trip saved = tripRepository.save(trip);
        log.info("Trip created: {} by {}", saved.getName(), username);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Trip findByIdForUser(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return tripRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Trip", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trip> getUserTrips(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return tripRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Override
    @Transactional
    public Trip addPlace(Long tripId, Long placeId, int dayNumber, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Trip trip = tripRepository.findByIdAndUserId(tripId, user.getId())
                .orElseThrow(() -> new UnauthorizedActionException("You don't own this trip"));
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place", placeId));

        if (tripItemRepository.existsByTripIdAndPlaceId(tripId, placeId)) {
            throw new com.smartcityguide.exception.DuplicateResourceException("Place already added to this trip");
        }

        long orderInDay = trip.getTripItems().stream()
                .filter(i -> i.getDayNumber().equals(dayNumber))
                .count() + 1;

        TripItem item = TripItem.builder()
                .trip(trip)
                .place(place)
                .dayNumber(dayNumber)
                .visitOrder((int) orderInDay)
                .build();

        tripItemRepository.save(item);
        log.info("Added place {} to trip {} day {}", placeId, tripId, dayNumber);
        return tripRepository.findById(tripId).orElseThrow();
    }

    @Override
    @Transactional
    public void removePlace(Long tripId, Long placeId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        tripRepository.findByIdAndUserId(tripId, user.getId())
                .orElseThrow(() -> new UnauthorizedActionException("You don't own this trip"));
        tripItemRepository.deleteByTripIdAndPlaceId(tripId, placeId);
        log.info("Removed place {} from trip {}", placeId, tripId);
    }

    @Override
    @Transactional
    public void deleteTrip(Long id, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Trip trip = tripRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new UnauthorizedActionException("You don't own this trip"));
        tripRepository.delete(trip);
        log.info("Trip {} deleted by {}", id, username);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return tripRepository.count();
    }
}
