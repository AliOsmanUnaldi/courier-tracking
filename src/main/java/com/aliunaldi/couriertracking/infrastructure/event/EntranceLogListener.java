package com.aliunaldi.couriertracking.infrastructure.event;

import com.aliunaldi.couriertracking.domain.event.StoreEntranceDetectedEvent;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.EntranceLog;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.EntranceLogJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class EntranceLogListener {

    private final EntranceLogJpaRepository entranceLogJpaRepository;

    @EventListener
    public void on(StoreEntranceDetectedEvent event) {
        log.info("StoreEntranceDetectedEvent received: courierId={}, storeId={}, time={}, dist={}",
                event.courierId(), event.storeId(), event.time(), event.distanceMeters());
        entranceLogJpaRepository.save(new EntranceLog(
                event.courierId(),
                event.storeId(),
                event.storeName(),
                event.time(),
                event.distanceMeters()
        ));
    }
}

