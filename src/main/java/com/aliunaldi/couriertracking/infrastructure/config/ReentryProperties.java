package com.aliunaldi.couriertracking.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "reentry")
@Getter
@Setter
public class ReentryProperties {
    private Duration window = Duration.ofMinutes(10);
}

