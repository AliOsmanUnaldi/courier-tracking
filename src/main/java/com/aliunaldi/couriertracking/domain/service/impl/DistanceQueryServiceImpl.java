package com.aliunaldi.couriertracking.domain.service.impl;

import com.aliunaldi.couriertracking.exception.BusinessException;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.CourierStateJpaRepository;
import com.aliunaldi.couriertracking.domain.service.DistanceQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DistanceQueryServiceImpl implements DistanceQueryService {

    private final CourierStateJpaRepository courierStateJpaRepository;

    @Override
    public Double getTotalTravelDistanceKm(Long courierId) throws BusinessException {
        return courierStateJpaRepository.findById(courierId)
                .map(e -> e.getTotalDistanceMeters() / 1000.0)
                .orElseThrow(() -> new BusinessException("Courier not found "));
    }
}
