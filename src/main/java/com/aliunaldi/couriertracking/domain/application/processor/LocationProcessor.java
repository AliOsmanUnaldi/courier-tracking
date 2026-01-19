package com.aliunaldi.couriertracking.domain.application.processor;

import com.aliunaldi.couriertracking.domain.application.detector.StoreProximityDetector;
import com.aliunaldi.couriertracking.domain.application.strategy.DistanceCalculator;
import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import com.aliunaldi.couriertracking.domain.service.StoreEntranceHandler;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.CourierState;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.LocationEvent;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.CourierStateJpaRepository;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.LocationEventJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LocationProcessor {

    private static final double STORE_RADIUS_METERS = 100.0;
    private static final int MAX_OPTIMISTIC_LOCK_RETRIES = 3;

    private final CourierStateJpaRepository courierStateJpaRepository;
    private final LocationEventJpaRepository locationEventJpaRepository;

    private final DistanceCalculator distanceCalculator;
    private final StoreProximityDetector proximityDetector;
    private final StoreEntranceHandler storeEntranceHandler;

    private final TransactionTemplate transactionTemplate;

    public void process(Long courierId, GeoPoint newPoint, Instant time) {

        int attempt = 0;

        while (true) {
            try {
                transactionTemplate.executeWithoutResult(status -> {

                    updateCourierState(courierId, newPoint, time);
                    saveLocationEvent(courierId, newPoint, time);

                    List<StoreProximityDetector.StoreDistance> nearStores = proximityDetector
                            .findStoresWithin(newPoint, STORE_RADIUS_METERS);

                    for (StoreProximityDetector.StoreDistance storeDistance : nearStores) {
                        storeEntranceHandler.handleEntranceIfAny(
                                courierId,
                                storeDistance.store(),
                                time,
                                storeDistance.distanceMeters()
                        );
                    }
                });

                return;

            } catch (ObjectOptimisticLockingFailureException e) {
                attempt++;
                if (attempt >= MAX_OPTIMISTIC_LOCK_RETRIES) {
                    throw e;
                }
            }
        }
    }

    private void updateCourierState(Long courierId, GeoPoint newPoint, Instant time) {
        CourierState state = courierStateJpaRepository.findById(courierId)
                .orElseGet(() -> new CourierState(courierId));

        GeoPoint lastPoint = getLastPoint(state);
        double delta = distanceCalculator.distanceMeters(lastPoint, newPoint);

        state.setTotalDistanceMeters(state.getTotalDistanceMeters() + Math.max(0.0, delta));
        state.setLastLat(newPoint.lat());
        state.setLastLng(newPoint.lng());
        state.setLastTime(time);

        courierStateJpaRepository.save(state);
    }

    private void saveLocationEvent(Long courierId, GeoPoint point, Instant time) {
        locationEventJpaRepository.save(new LocationEvent(
                courierId, time, point.lat(), point.lng()
        ));
    }

    private GeoPoint getLastPoint(CourierState state) {
        return (state.getLastLat() == null || state.getLastLng() == null)
                ? null
                : new GeoPoint(state.getLastLat(), state.getLastLng());
    }
}
