package com.aliunaldi.couriertracking.infrastructure.event;

import com.aliunaldi.couriertracking.domain.event.StoreEntranceDetectedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SpringDomainEventPublisherTest {

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private SpringDomainEventPublisher springDomainEventPublisher;

    @Test
    void shouldDelegateToSpringPublisher() {
        StoreEntranceDetectedEvent event = new StoreEntranceDetectedEvent(
                1L,
                10L,
                "Test Store",
                Instant.now(),
                5.0
        );

        springDomainEventPublisher.publish(event);

        verify(applicationEventPublisher).publishEvent(event);
    }
}