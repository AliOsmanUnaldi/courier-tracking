package com.aliunaldi.couriertracking.infrastructure.event;

import com.aliunaldi.couriertracking.domain.event.DomainEventPublisher;
import com.aliunaldi.couriertracking.domain.event.StoreEntranceDetectedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SpringDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    @Override
    public void publish(StoreEntranceDetectedEvent event) {
        publisher.publishEvent(event);
    }
}
