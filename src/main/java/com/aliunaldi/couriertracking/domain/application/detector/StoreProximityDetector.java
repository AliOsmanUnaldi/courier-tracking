package com.aliunaldi.couriertracking.domain.application.detector;

import com.aliunaldi.couriertracking.infrastructure.store.StoreRepository;
import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import com.aliunaldi.couriertracking.domain.model.Store;
import com.aliunaldi.couriertracking.domain.application.strategy.DistanceCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StoreProximityDetector {

    public record StoreDistance(Store store, double distanceMeters) {}

    private final StoreRepository storeRepository;
    private final DistanceCalculator distanceCalculator;

    public List<StoreDistance> findStoresWithin(GeoPoint point, double radiusMeters) {
        return storeRepository.getAllStores().stream()
                .map(store -> new StoreDistance(
                        store,
                        distanceCalculator.distanceMeters(point, store.getLocation())
                ))
                .filter(storeDistance -> storeDistance.distanceMeters <= radiusMeters)
                .toList();
    }
}

