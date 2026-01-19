package com.aliunaldi.couriertracking.domain.event;

import com.aliunaldi.couriertracking.infrastructure.event.EntranceLogListener;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.EntranceLog;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.EntranceLogJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EntranceLogListenerTest {

    @Mock
    private EntranceLogJpaRepository entranceLogJpaRepository;

    @InjectMocks
    private EntranceLogListener entranceLogListener;

    @Test
    void shouldSaveEntranceLog_WhenEventIsReceived() {
        StoreEntranceDetectedEvent event = new StoreEntranceDetectedEvent(
                123L,
                456L,
                "Ataşehir MMM Migros",
                Instant.now(),
                50.5
        );

        entranceLogListener.on(event);

        ArgumentCaptor<EntranceLog> captor = ArgumentCaptor.forClass(EntranceLog.class);
        verify(entranceLogJpaRepository).save(captor.capture());

        EntranceLog capturedLog = captor.getValue();
        assertEquals(event.courierId(), capturedLog.getCourierId());
        assertEquals(event.storeId(), capturedLog.getStoreId());
        assertEquals(event.storeName(), capturedLog.getStoreName());
        assertEquals(event.time(), capturedLog.getTime());
        assertEquals(event.distanceMeters(), capturedLog.getDistanceMeters());
    }
}