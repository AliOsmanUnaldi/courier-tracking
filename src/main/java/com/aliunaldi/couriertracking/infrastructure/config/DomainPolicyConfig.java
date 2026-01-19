package com.aliunaldi.couriertracking.infrastructure.config;

import com.aliunaldi.couriertracking.domain.policy.ReentryPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DomainPolicyConfig {

    private final ReentryProperties reentryProperties;

    @Bean
    public ReentryPolicy reentryPolicy() {
        return new ReentryPolicy(reentryProperties.getWindow());
    }
}
