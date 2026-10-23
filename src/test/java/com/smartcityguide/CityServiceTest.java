package com.smartcityguide;

import com.smartcityguide.entity.City;
import com.smartcityguide.exception.ResourceNotFoundException;
import com.smartcityguide.repository.CityRepository;
import com.smartcityguide.service.impl.CityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CityServiceTest {

    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private CityServiceImpl cityService;

    private City testCity;

    @BeforeEach
    void setUp() {
        testCity = City.builder()
                .id(1L)
                .name("New Delhi")
                .state("Delhi")
                .country("India")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("findAll returns active cities")
    void testFindAll() {
        when(cityRepository.findByActiveTrue()).thenReturn(List.of(testCity));

        List<City> cities = cityService.findAll();

        assertThat(cities).hasSize(1);
        assertThat(cities.get(0).getName()).isEqualTo("New Delhi");
        verify(cityRepository, times(1)).findByActiveTrue();
    }

    @Test
    @DisplayName("findById returns city when found")
    void testFindByIdSuccess() {
        when(cityRepository.findById(1L)).thenReturn(Optional.of(testCity));

        City city = cityService.findById(1L);

        assertThat(city).isNotNull();
        assertThat(city.getName()).isEqualTo("New Delhi");
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when not found")
    void testFindByIdNotFound() {
        when(cityRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cityService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("City");
    }

    @Test
    @DisplayName("save calls repository save")
    void testSaveCity() {
        when(cityRepository.save(any(City.class))).thenReturn(testCity);

        City saved = cityService.save(testCity);

        assertThat(saved).isNotNull();
        assertThat(saved.getName()).isEqualTo("New Delhi");
        verify(cityRepository, times(1)).save(testCity);
    }

    @Test
    @DisplayName("delete soft-deletes the city by setting active to false")
    void testSoftDelete() {
        when(cityRepository.findById(1L)).thenReturn(Optional.of(testCity));
        when(cityRepository.save(any(City.class))).thenReturn(testCity);

        cityService.delete(1L);

        assertThat(testCity.isActive()).isFalse();
        verify(cityRepository, times(1)).save(testCity);
    }
}
