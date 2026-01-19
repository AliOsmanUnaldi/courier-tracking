package com.aliunaldi.couriertracking.domain.service.impl;

import com.aliunaldi.couriertracking.api.dto.LocationIngestRequest;
import com.aliunaldi.couriertracking.domain.application.processor.LocationProcessor;
import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LocationIngestionServiceImplTest {

    @Mock
    private LocationProcessor locationProcessor;

    @InjectMocks
    private LocationIngestionServiceImpl locationIngestionService;

    @Test
    void shouldConvertRequestAndDelegateToProcessor() {
        Long courierId = 123L;
        Instant time = Instant.now();
        double lat = 40.9923;
        double lng = 29.1244;

        LocationIngestRequest request = new LocationIngestRequest(time, lat, lng);

        locationIngestionService.ingest(courierId, request);

        verify(locationProcessor).process(
                eq(courierId),
                eq(new GeoPoint(lat, lng)),
                eq(time)
        );
    }
}