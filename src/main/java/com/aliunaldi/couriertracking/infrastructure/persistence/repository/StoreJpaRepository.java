package com.aliunaldi.couriertracking.infrastructure.persistence.repository;

import com.aliunaldi.couriertracking.infrastructure.persistence.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreJpaRepository extends JpaRepository<Store, Long> {
}
