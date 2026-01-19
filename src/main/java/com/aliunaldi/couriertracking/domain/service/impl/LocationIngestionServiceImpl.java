package com.aliunaldi.couriertracking.domain.service.impl;

import com.aliunaldi.couriertracking.api.dto.LocationIngestRequest;
import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import com.aliunaldi.couriertracking.domain.application.processor.LocationProcessor;
import com.aliunaldi.couriertracking.domain.service.LocationIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LocationIngestionServiceImpl implements LocationIngestionService {

    private final LocationProcessor locationProcessor;

    @Override
    public void ingest(Long courierId, LocationIngestRequest request) {
        GeoPoint point = new GeoPoint(request.lat(), request.lng());
        locationProcessor.process(courierId, point, request.time());
    }
}
