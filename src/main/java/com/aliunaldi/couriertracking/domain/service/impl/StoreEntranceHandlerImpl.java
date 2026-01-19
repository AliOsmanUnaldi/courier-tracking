package com.aliunaldi.couriertracking.domain.service.impl;

import com.aliunaldi.couriertracking.domain.event.DomainEventPublisher;
import com.aliunaldi.couriertracking.domain.event.StoreEntranceDetectedEvent;
import com.aliunaldi.couriertracking.domain.model.Store;
import com.aliunaldi.couriertracking.domain.policy.ReentryPolicy;
import com.aliunaldi.couriertracking.domain.service.StoreEntranceHandler;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.CourierStoreEntranceState;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.CourierStoreEntranceStateJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StoreEntranceHandlerImpl implements StoreEntranceHandler {

    private final CourierStoreEntranceStateJpaRepository entranceStateJpaRepository;
    private final ReentryPolicy reentryPolicy;
    private final DomainEventPublisher eventPublisher;

    @Transactional
    public void handleEntranceIfAny(Long courierId, Store store, Instant time, double distanceMeters) {

        var optCourierStoreEntranceState = entranceStateJpaRepository
                .findByCourierIdAndStoreId(courierId, store.getId());
        Instant lastEntrance = optCourierStoreEntranceState
                .map(CourierStoreEntranceState::getLastEntranceTime).orElse(null);

        if (!reentryPolicy.isEntranceAllowed(lastEntrance, time)) return;

        upsertLastEntranceTime(courierId, store.getId(), time, optCourierStoreEntranceState);

        eventPublisher.publish(new StoreEntranceDetectedEvent(
                courierId,
                store.getId(),
                store.getName(),
                time,
                distanceMeters
        ));
    }

    private void upsertLastEntranceTime(Long courierId, Long storeId, Instant time,
                                        Optional<CourierStoreEntranceState> optionalCourierStoreEntranceState) {
        if (optionalCourierStoreEntranceState.isPresent()) {
            CourierStoreEntranceState courierStoreEntranceState = optionalCourierStoreEntranceState.get();
            courierStoreEntranceState.setLastEntranceTime(time);
            entranceStateJpaRepository.save(courierStoreEntranceState);
        } else {
            entranceStateJpaRepository.save(new CourierStoreEntranceState(courierId, storeId, time));
        }
    }
}
