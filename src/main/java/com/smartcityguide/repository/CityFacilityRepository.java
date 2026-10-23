package com.smartcityguide.repository;

import com.smartcityguide.entity.CityFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityFacilityRepository extends JpaRepository<CityFacility, Long> {

    List<CityFacility> findByCityIdOrderByNameAsc(Long cityId);

    List<CityFacility> findByCityIdAndFacilityTypeOrderByNameAsc(
            Long cityId, CityFacility.FacilityType facilityType);
}
