package com.aliunaldi.couriertracking.domain.policy;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReentryPolicyTest {

    private final ReentryPolicy policy = new ReentryPolicy(Duration.ofMinutes(1));

    @Test
    void shouldAllowEntrance_WhenLastEntranceIsNull() {
        assertTrue(policy.isEntranceAllowed(null, Instant.now()));
    }

    @Test
    void shouldAllowEntrance_WhenTimeElapsedIsGreaterThanWindow() {
        Instant now = Instant.now();
        Instant lastEntrance = now.minus(Duration.ofSeconds(61));

        assertTrue(policy.isEntranceAllowed(lastEntrance, now));
    }

    @Test
    void shouldBlockEntrance_WhenTimeElapsedIsLessThanWindow() {
        Instant now = Instant.now();
        Instant lastEntrance = now.minus(Duration.ofSeconds(59));

        assertFalse(policy.isEntranceAllowed(lastEntrance, now));
    }

    @Test
    void shouldBlockEntrance_WhenTimeElapsedIsEqualToWindow() {
        Instant now = Instant.now();
        Instant lastEntrance = now.minus(Duration.ofMinutes(1));

        assertFalse(policy.isEntranceAllowed(lastEntrance, now));
    }
}