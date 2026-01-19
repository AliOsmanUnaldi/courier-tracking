package com.aliunaldi.couriertracking.domain.service;

import com.aliunaldi.couriertracking.api.dto.LocationIngestRequest;

public interface LocationIngestionService {
    void ingest(Long courierId, LocationIngestRequest request);
}
