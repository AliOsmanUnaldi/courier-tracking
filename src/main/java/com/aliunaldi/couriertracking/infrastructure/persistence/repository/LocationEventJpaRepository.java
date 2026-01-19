package com.aliunaldi.couriertracking.infrastructure.persistence.repository;

import com.aliunaldi.couriertracking.infrastructure.persistence.entity.LocationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationEventJpaRepository extends JpaRepository<LocationEvent, Long> {
}