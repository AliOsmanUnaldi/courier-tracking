package com.aliunaldi.couriertracking.domain.service.impl;

import com.aliunaldi.couriertracking.api.dto.EntranceLogResponse;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.EntranceLog;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.EntranceLogJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntranceLogServiceImplTest {

    @Mock
    private EntranceLogJpaRepository entranceLogJpaRepository;

    @InjectMocks
    private EntranceLogServiceImpl entranceLogService;

    @Test
    void shouldReturnMappedLogs_WhenLogsExist() {
        Long courierId = 1L;
        Instant now = Instant.now();

        EntranceLog log1 = new EntranceLog(courierId, 100L, "Store A", now, 10.0);
        EntranceLog log2 = new EntranceLog(courierId, 101L, "Store B", now.plusSeconds(60), 20.0);

        when(entranceLogJpaRepository.findByCourierIdOrderByTimeAsc(courierId))
                .thenReturn(List.of(log1, log2));

        List<EntranceLogResponse> result = entranceLogService.getEntranceLogsForCourier(courierId);

        assertEquals(2, result.size());

        assertEquals(log1.getCourierId(), result.get(0).courierId());
        assertEquals(log1.getStoreName(), result.get(0).storeName());
        assertEquals(log1.getDistanceMeters(), result.get(0).distanceMeters());

        assertEquals(log2.getStoreName(), result.get(1).storeName());
    }

    @Test
    void shouldReturnEmptyList_WhenNoLogsExist() {
        Long courierId = 2L;

        when(entranceLogJpaRepository.findByCourierIdOrderByTimeAsc(courierId))
                .thenReturn(Collections.emptyList());

        List<EntranceLogResponse> result = entranceLogService.getEntranceLogsForCourier(courierId);

        assertTrue(result.isEmpty());
        verify(entranceLogJpaRepository).findByCourierIdOrderByTimeAsc(courierId);
    }
}