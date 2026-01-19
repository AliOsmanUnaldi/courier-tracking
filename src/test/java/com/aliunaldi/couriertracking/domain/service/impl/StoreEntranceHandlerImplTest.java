package com.aliunaldi.couriertracking.domain.service.impl;

import com.aliunaldi.couriertracking.domain.event.DomainEventPublisher;
import com.aliunaldi.couriertracking.domain.event.StoreEntranceDetectedEvent;
import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import com.aliunaldi.couriertracking.domain.model.Store;
import com.aliunaldi.couriertracking.domain.policy.ReentryPolicy;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.CourierStoreEntranceState;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.CourierStoreEntranceStateJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreEntranceHandlerImplTest {

    @Mock
    private CourierStoreEntranceStateJpaRepository entranceStateJpaRepository;

    @Mock
    private ReentryPolicy reentryPolicy;

    @Mock
    private DomainEventPublisher eventPublisher;

    @InjectMocks
    private StoreEntranceHandlerImpl storeEntranceHandler;

    @Test
    void shouldHandleFirstTimeEntranceCorrectly() {
        Long courierId = 1L;
        Store store = new Store(100L, "Migros A", new GeoPoint(40.0, 29.0));
        Instant now = Instant.now();
        double dist = 50.0;

        when(entranceStateJpaRepository.findByCourierIdAndStoreId(courierId, store.getId()))
                .thenReturn(Optional.empty());

        when(reentryPolicy.isEntranceAllowed(null, now)).thenReturn(true);

        storeEntranceHandler.handleEntranceIfAny(courierId, store, now, dist);

        ArgumentCaptor<CourierStoreEntranceState> stateCaptor = ArgumentCaptor.forClass(CourierStoreEntranceState.class);
        verify(entranceStateJpaRepository).save(stateCaptor.capture());

        CourierStoreEntranceState savedState = stateCaptor.getValue();
        assertEquals(courierId, savedState.getCourierId());
        assertEquals(store.getId(), savedState.getStoreId());
        assertEquals(now, savedState.getLastEntranceTime());

        verify(eventPublisher).publish(any(StoreEntranceDetectedEvent.class));
    }

    @Test
    void shouldUpdateStateAndPublishEvent_WhenReentryIsAllowed() {
        Long courierId = 1L;
        Store store = new Store(100L, "Migros A", new GeoPoint(40.0, 29.0));
        Instant now = Instant.now();
        Instant lastEntrance = now.minusSeconds(3600);

        CourierStoreEntranceState existingState = new CourierStoreEntranceState(courierId, store.getId(), lastEntrance);

        when(entranceStateJpaRepository.findByCourierIdAndStoreId(courierId, store.getId()))
                .thenReturn(Optional.of(existingState));

        when(reentryPolicy.isEntranceAllowed(lastEntrance, now)).thenReturn(true);

        storeEntranceHandler.handleEntranceIfAny(courierId, store, now, 10.0);

        verify(entranceStateJpaRepository).save(existingState);
        assertEquals(now, existingState.getLastEntranceTime());

        verify(eventPublisher).publish(any(StoreEntranceDetectedEvent.class));
    }

    @Test
    void shouldDoNothing_WhenReentryIsNotAllowed() {
        Long courierId = 1L;
        Store store = new Store(100L, "Migros A", new GeoPoint(40.0, 29.0));
        Instant now = Instant.now();
        Instant lastEntrance = now.minusSeconds(30);

        CourierStoreEntranceState existingState = new CourierStoreEntranceState(courierId, store.getId(), lastEntrance);

        when(entranceStateJpaRepository.findByCourierIdAndStoreId(courierId, store.getId()))
                .thenReturn(Optional.of(existingState));

        when(reentryPolicy.isEntranceAllowed(lastEntrance, now)).thenReturn(false);

        storeEntranceHandler.handleEntranceIfAny(courierId, store, now, 10.0);

        verify(entranceStateJpaRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }
}