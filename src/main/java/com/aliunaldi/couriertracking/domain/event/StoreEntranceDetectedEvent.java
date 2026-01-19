package com.aliunaldi.couriertracking.domain.event;

import java.time.Instant;

public record StoreEntranceDetectedEvent(Long courierId, Long storeId, String storeName,
                                         Instant time, double distanceMeters) {
}
