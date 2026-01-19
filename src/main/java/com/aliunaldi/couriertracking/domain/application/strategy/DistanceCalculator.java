package com.aliunaldi.couriertracking.domain.application.strategy;

import com.aliunaldi.couriertracking.domain.model.GeoPoint;

public interface DistanceCalculator {
    double distanceMeters(GeoPoint a, GeoPoint b);
}
