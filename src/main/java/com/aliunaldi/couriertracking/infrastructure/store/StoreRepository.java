package com.aliunaldi.couriertracking.infrastructure.store;

import com.aliunaldi.couriertracking.domain.model.Store;

import java.util.List;

public interface StoreRepository {
    List<Store> getAllStores();
}
