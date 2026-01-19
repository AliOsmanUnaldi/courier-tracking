package com.aliunaldi.couriertracking.domain.service;

import com.aliunaldi.couriertracking.api.dto.EntranceLogResponse;

import java.util.List;

public interface EntranceLogService {
    List<EntranceLogResponse> getEntranceLogsForCourier(Long courierId);
}
