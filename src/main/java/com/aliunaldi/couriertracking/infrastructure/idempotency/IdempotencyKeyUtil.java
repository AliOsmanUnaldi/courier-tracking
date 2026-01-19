package com.aliunaldi.couriertracking.infrastructure.idempotency;

import java.time.Instant;

public final class IdempotencyKeyUtil {

    private IdempotencyKeyUtil() {}

    public static String keyFor(Long courierId, Instant timestamp) {
        long bucket = (timestamp.getEpochSecond() / 10) * 10;
        return courierId + ":" + bucket;
    }
}
