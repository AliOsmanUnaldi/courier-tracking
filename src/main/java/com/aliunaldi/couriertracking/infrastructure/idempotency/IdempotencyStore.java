package com.aliunaldi.couriertracking.infrastructure.idempotency;

import com.aliunaldi.couriertracking.infrastructure.config.IdempotencyProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class IdempotencyStore {

    private final Map<String, Instant> seen = new ConcurrentHashMap<>();
    private final Clock clock = Clock.systemUTC();
    private final Duration ttl;

    public IdempotencyStore(IdempotencyProperties properties) {
        this.ttl = properties.getTtl();
    }

    public boolean isDuplicateAndMark(String key) {
        Instant now = Instant.now(clock);
        Instant existing = seen.putIfAbsent(key, now);
        return existing != null;
    }

    @Scheduled(fixedDelay = 60_000)
    public void cleanup() {
        Instant now = Instant.now(clock);
        seen.entrySet().removeIf(e -> e.getValue().plus(ttl).isBefore(now));
    }
}

