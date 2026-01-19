package com.aliunaldi.couriertracking.infrastructure.persistence.repository;

import com.aliunaldi.couriertracking.infrastructure.persistence.entity.CourierState;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourierStateJpaRepository extends JpaRepository<CourierState, Long> {
}
