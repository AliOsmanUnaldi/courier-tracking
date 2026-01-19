package com.aliunaldi.couriertracking.domain.service;

import com.aliunaldi.couriertracking.exception.BusinessException;

public interface DistanceQueryService {
    Double getTotalTravelDistanceKm(Long courierId) throws BusinessException;
}
