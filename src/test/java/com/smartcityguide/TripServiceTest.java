package com.smartcityguide;

import com.smartcityguide.dto.TripRequest;
import com.smartcityguide.entity.Place;
import com.smartcityguide.entity.Trip;
import com.smartcityguide.entity.TripItem;
import com.smartcityguide.entity.User;
import com.smartcityguide.exception.UnauthorizedActionException;
import com.smartcityguide.repository.*;
import com.smartcityguide.service.impl.TripServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {

    @Mock
    private TripRepository tripRepository;
    @Mock
    private TripItemRepository tripItemRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PlaceRepository placeRepository;
    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private TripServiceImpl tripService;

    private User testUser;
    private Trip testTrip;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("traveler")
                .email("traveler@example.com")
                .role(User.Role.ROLE_USER)
                .build();

        testTrip = Trip.builder()
                .id(10L)
                .name("Delhi Weekend Trip")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusDays(2))
                .budget(new BigDecimal("1500"))
                .user(testUser)
                .tripItems(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("createTrip succeeds with valid dates")
    void testCreateTripSuccess() {
        TripRequest req = new TripRequest();
        req.setName("Delhi Weekend Trip");
        req.setStartDate(LocalDate.now());
        req.setEndDate(LocalDate.now().plusDays(2));
        req.setBudget(new BigDecimal("1500"));

        when(userRepository.findByUsername("traveler")).thenReturn(Optional.of(testUser));
        when(tripRepository.save(any(Trip.class))).thenReturn(testTrip);

        Trip created = tripService.createTrip(req, "traveler");

        assertThat(created).isNotNull();
        assertThat(created.getName()).isEqualTo("Delhi Weekend Trip");
        verify(tripRepository, times(1)).save(any(Trip.class));
    }

    @Test
    @DisplayName("createTrip throws exception when end date is before start date")
    void testCreateTripInvalidDates() {
        TripRequest req = new TripRequest();
        req.setName("Invalid Dates Trip");
        req.setStartDate(LocalDate.now().plusDays(5));
        req.setEndDate(LocalDate.now()); // End before start

        assertThatThrownBy(() -> tripService.createTrip(req, "traveler"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("End date must be after start date");
    }

    @Test
    @DisplayName("Budget exceeded logic calculates correctly")
    void testBudgetExceeded() {
        Place place1 = Place.builder().id(101L).name("P1").estimatedCost(new BigDecimal("1000")).build();
        Place place2 = Place.builder().id(102L).name("P2").estimatedCost(new BigDecimal("800")).build();

        testTrip.getTripItems().add(TripItem.builder().trip(testTrip).place(place1).dayNumber(1).build());
        testTrip.getTripItems().add(TripItem.builder().trip(testTrip).place(place2).dayNumber(1).build());

        // Total cost = 1800, budget = 1500 -> exceeded
        assertThat(testTrip.getTotalEstimatedCost()).isEqualByComparingTo("1800");
        assertThat(testTrip.isBudgetExceeded()).isTrue();
    }

    @Test
    @DisplayName("deleteTrip throws UnauthorizedActionException if user is not owner")
    void testDeleteTripUnauthorized() {
        when(userRepository.findByUsername("hacker")).thenReturn(Optional.of(testUser));
        when(tripRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tripService.deleteTrip(10L, "hacker"))
                .isInstanceOf(UnauthorizedActionException.class);
    }
}
