package com.aliunaldi.couriertracking.infrastructure.persistence.repository;

import com.aliunaldi.couriertracking.infrastructure.persistence.entity.EntranceLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntranceLogJpaRepository extends JpaRepository<EntranceLog, Long> {
    List<EntranceLog> findByCourierIdOrderByTimeAsc(Long courierId);
}
