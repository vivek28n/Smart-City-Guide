package com.smartcityguide.service;

import com.smartcityguide.entity.City;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CityService {
    List<City> findAll();
    Page<City> findAll(Pageable pageable);
    City findById(Long id);
    List<City> search(String query);
    List<City> findFeatured();
    City save(City city);
    void delete(Long id);
    long count();
}
