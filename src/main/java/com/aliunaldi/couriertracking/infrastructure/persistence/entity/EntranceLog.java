package com.aliunaldi.couriertracking.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "entrance_log")
@NoArgsConstructor
@Getter
@Setter
public class EntranceLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Column(name = "courier_id")
    private Long courierId;
    @Column(name = "store_id")
    private Long storeId;
    @Column(name = "store_name")
    private String storeName;
    @Column(name = "time")
    private Instant time;
    @Column(name = "distance_meters")
    private double distanceMeters;

    public EntranceLog(Long courierId, Long storeId, String storeName, Instant time, double distanceMeters) {
        this.courierId = courierId;
        this.storeId = storeId;
        this.storeName = storeName;
        this.time = time;
        this.distanceMeters = distanceMeters;
    }
}

