package com.aliunaldi.couriertracking.domain.service.impl;

import com.aliunaldi.couriertracking.api.dto.EntranceLogResponse;
import com.aliunaldi.couriertracking.domain.service.EntranceLogService;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.EntranceLogJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntranceLogServiceImpl implements EntranceLogService {

    private final EntranceLogJpaRepository entranceLogJpaRepository;

    @Override
    public List<EntranceLogResponse> getEntranceLogsForCourier(Long courierId) {
        var logs = entranceLogJpaRepository.findByCourierIdOrderByTimeAsc(courierId);

        return logs.stream()
                .map(entranceLog -> new EntranceLogResponse(
                        entranceLog.getCourierId(),
                        entranceLog.getStoreId(),
                        entranceLog.getStoreName(),
                        entranceLog.getTime(),
                        entranceLog.getDistanceMeters()
                ))
                .toList();
    }
}
