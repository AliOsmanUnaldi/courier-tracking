package com.aliunaldi.couriertracking.infrastructure.persistence.repository;


import com.aliunaldi.couriertracking.infrastructure.persistence.entity.CourierStoreEntranceState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CourierStoreEntranceStateJpaRepository extends JpaRepository<CourierStoreEntranceState, Long> {
    Optional<CourierStoreEntranceState> findByCourierIdAndStoreId(Long courierId, Long storeId);
}
