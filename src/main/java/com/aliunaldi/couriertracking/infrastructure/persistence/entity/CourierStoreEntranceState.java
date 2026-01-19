package com.aliunaldi.couriertracking.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "courier_store_entrance_state",
        uniqueConstraints = @UniqueConstraint(columnNames = {"courier_id", "store_id"})
)
@NoArgsConstructor
@Getter
@Setter
public class CourierStoreEntranceState {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Column(name = "courier_id")
    private Long courierId;
    @Column(name = "store_id")
    private Long storeId;
    @Column(name = "last_entrance_time")
    private Instant lastEntranceTime;

    public CourierStoreEntranceState(Long courierId, Long storeId, Instant lastEntranceTime) {
        this.courierId = courierId;
        this.storeId = storeId;
        this.lastEntranceTime = lastEntranceTime;
    }
}

