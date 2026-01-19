package com.aliunaldi.couriertracking.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "courier_state")
@NoArgsConstructor
@Getter
@Setter
public class CourierState {
    @Id
    @Column(name = "courier_id")
    private Long courierId;
    @Column(name = "last_lat")
    private Double lastLat;
    @Column(name = "last_lng")
    private Double lastLng;
    @Column(name = "last_time")
    private Instant lastTime;
    @Column(name = "total_distance_meters")
    private double totalDistanceMeters;
    @Version
    @Column(name = "version")
    private long version;

    public CourierState(Long courierId) {
        this.courierId = courierId;
    }
}
