package com.aliunaldi.couriertracking.domain.event;

public interface DomainEventPublisher {
    void publish(StoreEntranceDetectedEvent event);
}
