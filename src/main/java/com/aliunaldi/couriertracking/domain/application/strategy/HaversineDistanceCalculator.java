package com.aliunaldi.couriertracking.domain.application.strategy;

import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import org.springframework.stereotype.Component;

@Component
public class HaversineDistanceCalculator implements DistanceCalculator{

    private static final double EARTH_RADIUS_M = 6371000.0;

    //Haversine formula
    @Override
    public double distanceMeters(GeoPoint a, GeoPoint b) {
        if (a == null || b == null) return 0.0;

        double lat1 = Math.toRadians(a.lat());
        double lon1 = Math.toRadians(a.lng());
        double lat2 = Math.toRadians(b.lat());
        double lon2 = Math.toRadians(b.lng());

        double dLat = lat2 - lat1;
        double dLon = lon2 - lon1;

        double sinLat = Math.sin(dLat / 2);
        double sinLon = Math.sin(dLon / 2);

        double h = sinLat * sinLat + Math.cos(lat1) * Math.cos(lat2) * sinLon * sinLon;
        double c = 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
        return EARTH_RADIUS_M * c;
    }
}
