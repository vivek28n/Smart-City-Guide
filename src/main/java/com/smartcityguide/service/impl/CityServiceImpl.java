package com.smartcityguide.service.impl;

import com.smartcityguide.entity.City;
import com.smartcityguide.exception.ResourceNotFoundException;
import com.smartcityguide.repository.CityRepository;
import com.smartcityguide.service.CityService;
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
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;

    @Override
    @Transactional(readOnly = true)
    public List<City> findAll() {
        return cityRepository.findByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<City> findAll(Pageable pageable) {
        return cityRepository.findByActiveTrue(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public City findById(Long id) {
        return cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("City", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<City> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        return cityRepository.searchCities(query.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<City> findFeatured() {
        return cityRepository.findTop6ByActiveTrueOrderByNameAsc();
    }

    @Override
    @Transactional
    public City save(City city) {
        City saved = cityRepository.save(city);
        log.info("City saved: {}", saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        City city = cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("City", id));
        city.setActive(false);
        cityRepository.save(city); // Soft delete
        log.info("City soft-deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return cityRepository.findByActiveTrue().size();
    }
}
