package com.aliunaldi.couriertracking.api.dto;

import java.time.Instant;

public record EntranceLogResponse(Long courierId,
                                  Long storeId,
                                  String storeName,
                                  Instant time,
                                  Double distanceMeters) {
}
