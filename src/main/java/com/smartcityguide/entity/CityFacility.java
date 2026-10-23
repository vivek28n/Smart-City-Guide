package com.smartcityguide.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "city_facilities", indexes = {
    @Index(name = "idx_facility_city", columnList = "city_id"),
    @Index(name = "idx_facility_type", columnList = "facilityType")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CityFacility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private FacilityType facilityType;

    @Column(length = 300)
    private String address;

    @Column(length = 20)
    private String phone;

    @Column(length = 200)
    private String openingHours;

    private Double latitude;
    private Double longitude;

    @Column(length = 500)
    private String directionsUrl;

    @Column(nullable = false)
    @Builder.Default
    private boolean verified = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    public enum FacilityType {
        HOSPITAL, POLICE_STATION, ATM, METRO_STATION, BUS_TERMINAL, AIRPORT, PHARMACY, FIRE_STATION, POST_OFFICE, TOURIST_INFO
    }
}
