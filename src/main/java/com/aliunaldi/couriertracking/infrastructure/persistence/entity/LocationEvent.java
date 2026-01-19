package com.aliunaldi.couriertracking.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "location_event")
@NoArgsConstructor
@Getter
@Setter
public class LocationEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Column(name = "courier_id")
    private Long courierId;
    @Column(name = "time")
    private Instant time;
    @Column(name = "lat")
    private double lat;
    @Column(name = "lng")
    private double lng;

    public LocationEvent(Long courierId, Instant time, double lat, double lng) {
        this.courierId = courierId;
        this.time = time;
        this.lat = lat;
        this.lng = lng;
    }
}
