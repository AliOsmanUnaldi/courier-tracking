package com.aliunaldi.couriertracking.domain.application.detector;

import com.aliunaldi.couriertracking.domain.application.strategy.DistanceCalculator;
import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import com.aliunaldi.couriertracking.domain.model.Store;
import com.aliunaldi.couriertracking.infrastructure.store.StoreRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class StoreProximityDetectorTest {

    private final StoreRepository storeRepository = Mockito.mock(StoreRepository.class);
    private final DistanceCalculator distanceCalculator = Mockito.mock(DistanceCalculator.class);

    private final StoreProximityDetector detector =
            new StoreProximityDetector(storeRepository, distanceCalculator);

    @Test
    void findStoresWithin_returnsOnlyStoresInsideRadius_includingBoundary() {
        // given
        GeoPoint courierPoint = new GeoPoint(41.0, 29.0);
        double radiusMeters = 100.0;

        Store s1 = new Store(1L, "Store-1", new GeoPoint(41.001, 29.001));
        Store s2 = new Store(2L, "Store-2", new GeoPoint(41.002, 29.002));
        Store s3 = new Store(3L, "Store-3", new GeoPoint(41.003, 29.003));

        when(storeRepository.getAllStores()).thenReturn(List.of(s1, s2, s3));

        // distance decisions:
        // s1 = 50 -> include
        // s2 = 100 -> include (boundary)
        // s3 = 150 -> exclude
        when(distanceCalculator.distanceMeters(courierPoint, s1.getLocation())).thenReturn(50.0);
        when(distanceCalculator.distanceMeters(courierPoint, s2.getLocation())).thenReturn(100.0);
        when(distanceCalculator.distanceMeters(courierPoint, s3.getLocation())).thenReturn(150.0);

        // when
        List<StoreProximityDetector.StoreDistance> result =
                detector.findStoresWithin(courierPoint, radiusMeters);

        // then
        assertThat(result).hasSize(2);

        assertThat(result.get(0).store()).isEqualTo(s1);
        assertThat(result.get(0).distanceMeters()).isEqualTo(50.0);

        assertThat(result.get(1).store()).isEqualTo(s2);
        assertThat(result.get(1).distanceMeters()).isEqualTo(100.0);
    }

    @Test
    void findStoresWithin_whenNoStores_returnsEmptyList() {
        // given
        GeoPoint courierPoint = new GeoPoint(41.0, 29.0);
        when(storeRepository.getAllStores()).thenReturn(List.of());

        // when
        List<StoreProximityDetector.StoreDistance> result =
                detector.findStoresWithin(courierPoint, 100.0);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void findStoresWithin_whenRadiusIsZero_includesOnlyZeroDistanceStores() {
        // given
        GeoPoint courierPoint = new GeoPoint(41.0, 29.0);
        Store s1 = new Store(1L, "Store-1", new GeoPoint(41.0, 29.0));
        Store s2 = new Store(2L, "Store-2", new GeoPoint(41.001, 29.001));

        when(storeRepository.getAllStores()).thenReturn(List.of(s1, s2));
        when(distanceCalculator.distanceMeters(courierPoint, s1.getLocation())).thenReturn(0.0);
        when(distanceCalculator.distanceMeters(courierPoint, s2.getLocation())).thenReturn(0.1);

        // when
        List<StoreProximityDetector.StoreDistance> result =
                detector.findStoresWithin(courierPoint, 0.0);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).store()).isEqualTo(s1);
        assertThat(result.get(0).distanceMeters()).isEqualTo(0.0);
    }
}
