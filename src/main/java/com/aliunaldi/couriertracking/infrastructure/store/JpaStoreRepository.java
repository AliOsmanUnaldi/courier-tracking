package com.aliunaldi.couriertracking.infrastructure.store;

import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import com.aliunaldi.couriertracking.domain.model.Store;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.StoreJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaStoreRepository implements StoreRepository {

    private final StoreJpaRepository storeJpaRepository;
    private List<Store> cache = List.of();

    //can use Redis or other caching mechanism for better performance in real-world applications
    @Override
    public List<Store> getAllStores() {
        return cache;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        this.cache = loadAllStores();
    }

    private List<Store> loadAllStores() {
        return storeJpaRepository.findAll().stream()
                .map(e -> new Store(
                        e.getId(),
                        e.getName(),
                        new GeoPoint(e.getLat(), e.getLng())
                ))
                .toList();
    }
}
