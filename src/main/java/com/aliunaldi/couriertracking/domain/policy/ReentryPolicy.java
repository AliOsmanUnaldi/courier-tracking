package com.aliunaldi.couriertracking.domain.policy;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public class ReentryPolicy {

    private final Duration reentryWindow;

    public ReentryPolicy(Duration reentryWindow) {
        this.reentryWindow = Objects.requireNonNull(reentryWindow, "reentryWindow must not be null");
    }

    public boolean isEntranceAllowed(Instant lastEntranceTime, Instant now) {
        if (lastEntranceTime == null) return true;
        return Duration.between(lastEntranceTime, now).compareTo(reentryWindow) > 0;
    }
}
