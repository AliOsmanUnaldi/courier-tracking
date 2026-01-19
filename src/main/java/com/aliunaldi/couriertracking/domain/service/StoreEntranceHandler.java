package com.aliunaldi.couriertracking.domain.service;

import com.aliunaldi.couriertracking.domain.model.Store;

import java.time.Instant;

public interface StoreEntranceHandler {
    void handleEntranceIfAny(Long courierId, Store store, Instant time, double distanceMeters);
}
