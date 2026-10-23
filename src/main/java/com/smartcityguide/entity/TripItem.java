package com.smartcityguide.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "trip_items", indexes = {
    @Index(name = "idx_tripitem_trip", columnList = "trip_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Builder.Default
    private Integer dayNumber = 1;

    @Column(nullable = false)
    @Builder.Default
    private Integer visitOrder = 1;

    @Column(length = 500)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;
}
