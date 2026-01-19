package com.aliunaldi.couriertracking.domain.application.processor;

import com.aliunaldi.couriertracking.domain.application.detector.StoreProximityDetector;
import com.aliunaldi.couriertracking.domain.application.strategy.DistanceCalculator;
import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import com.aliunaldi.couriertracking.domain.model.Store;
import com.aliunaldi.couriertracking.domain.service.StoreEntranceHandler;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.CourierState;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.LocationEvent;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.CourierStateJpaRepository;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.LocationEventJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationProcessorTest {

    @Mock
    private CourierStateJpaRepository courierStateJpaRepository;
    @Mock
    private LocationEventJpaRepository locationEventJpaRepository;
    @Mock
    private DistanceCalculator distanceCalculator;
    @Mock
    private StoreProximityDetector proximityDetector;
    @Mock
    private StoreEntranceHandler storeEntranceHandler;
    @Mock
    private TransactionTemplate transactionTemplate;

    private LocationProcessor locationProcessor;

    @BeforeEach
    void setUp() {
        locationProcessor = new LocationProcessor(
                courierStateJpaRepository,
                locationEventJpaRepository,
                distanceCalculator,
                proximityDetector,
                storeEntranceHandler,
                transactionTemplate
        );

        doAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Consumer<TransactionStatus> cb = invocation.getArgument(0);
            cb.accept(null);
            return null;
        }).when(transactionTemplate).executeWithoutResult(any());
    }

    @Test
    void process_ShouldCreateNewState_WhenCourierIsNew() {
        Long courierId = 1L;
        GeoPoint newPoint = new GeoPoint(40.0, 29.0);
        Instant now = Instant.now();

        when(courierStateJpaRepository.findById(courierId)).thenReturn(Optional.empty());
        when(distanceCalculator.distanceMeters(isNull(), eq(newPoint))).thenReturn(0.0);
        when(proximityDetector.findStoresWithin(any(), anyDouble())).thenReturn(Collections.emptyList());

        locationProcessor.process(courierId, newPoint, now);

        ArgumentCaptor<CourierState> stateCaptor = ArgumentCaptor.forClass(CourierState.class);
        verify(courierStateJpaRepository).save(stateCaptor.capture());

        CourierState savedState = stateCaptor.getValue();
        assertEquals(0.0, savedState.getTotalDistanceMeters());
        assertEquals(40.0, savedState.getLastLat());
        assertEquals(29.0, savedState.getLastLng());
        assertEquals(now, savedState.getLastTime());

        verify(locationEventJpaRepository).save(any(LocationEvent.class));
        verify(storeEntranceHandler, never()).handleEntranceIfAny(anyLong(), any(), any(), anyDouble());
        verify(transactionTemplate).executeWithoutResult(any());
    }

    @Test
    void process_ShouldUpdateExistingState_WhenCourierExists() {
        Long courierId = 2L;
        GeoPoint newPoint = new GeoPoint(41.0, 29.0);
        Instant now = Instant.now();

        CourierState existingState = new CourierState(courierId);
        existingState.setTotalDistanceMeters(100.0);
        existingState.setLastLat(40.0);
        existingState.setLastLng(29.0);

        when(courierStateJpaRepository.findById(courierId)).thenReturn(Optional.of(existingState));
        when(distanceCalculator.distanceMeters(any(GeoPoint.class), eq(newPoint))).thenReturn(50.0);
        when(proximityDetector.findStoresWithin(any(), anyDouble())).thenReturn(Collections.emptyList());

        locationProcessor.process(courierId, newPoint, now);

        ArgumentCaptor<CourierState> stateCaptor = ArgumentCaptor.forClass(CourierState.class);
        verify(courierStateJpaRepository).save(stateCaptor.capture());

        CourierState updatedState = stateCaptor.getValue();
        assertEquals(150.0, updatedState.getTotalDistanceMeters());
        assertEquals(41.0, updatedState.getLastLat());
        assertEquals(29.0, updatedState.getLastLng());
        assertEquals(now, updatedState.getLastTime());

        verify(locationEventJpaRepository).save(any(LocationEvent.class));
        verify(transactionTemplate).executeWithoutResult(any());
    }

    @Test
    void process_ShouldCallEntranceHandler_WhenStoresNearby() {
        Long courierId = 3L;
        GeoPoint point = new GeoPoint(40.0, 29.0);
        Instant time = Instant.now();

        when(courierStateJpaRepository.findById(courierId)).thenReturn(Optional.empty());
        when(distanceCalculator.distanceMeters(isNull(), eq(point))).thenReturn(0.0);

        Store store1 = new Store(1L, "Test1", new GeoPoint(40.0, 29.0));
        Store store2 = new Store(2L, "Test2", new GeoPoint(40.0, 29.001));

        List<StoreProximityDetector.StoreDistance> nearbyStores = List.of(
                new StoreProximityDetector.StoreDistance(store1, 10.0),
                new StoreProximityDetector.StoreDistance(store2, 50.0)
        );

        when(proximityDetector.findStoresWithin(eq(point), eq(100.0))).thenReturn(nearbyStores);

        locationProcessor.process(courierId, point, time);

        verify(storeEntranceHandler).handleEntranceIfAny(courierId, store1, time, 10.0);
        verify(storeEntranceHandler).handleEntranceIfAny(courierId, store2, time, 50.0);
        verify(storeEntranceHandler, times(2)).handleEntranceIfAny(anyLong(), any(), any(), anyDouble());

        verify(locationEventJpaRepository).save(any(LocationEvent.class));
        verify(transactionTemplate).executeWithoutResult(any());
    }

    @Test
    void process_ShouldRetry_WhenOptimisticLockOccurs() {
        Long courierId = 4L;
        GeoPoint point = new GeoPoint(40.0, 29.0);
        Instant time = Instant.now();

        when(courierStateJpaRepository.findById(courierId)).thenReturn(Optional.empty());
        when(distanceCalculator.distanceMeters(isNull(), eq(point))).thenReturn(0.0);
        when(proximityDetector.findStoresWithin(any(), anyDouble())).thenReturn(Collections.emptyList());

        doThrow(new ObjectOptimisticLockingFailureException(CourierState.class, courierId))
                .doAnswer(inv -> inv.getArgument(0))
                .when(courierStateJpaRepository).save(any(CourierState.class));

        locationProcessor.process(courierId, point, time);

        verify(courierStateJpaRepository, times(2)).save(any(CourierState.class));
        verify(locationEventJpaRepository).save(any(LocationEvent.class));
        verify(transactionTemplate, atLeastOnce()).executeWithoutResult(any());
    }
}
