package com.aliunaldi.couriertracking.infrastructure.config;

import com.aliunaldi.couriertracking.infrastructure.store.StoresJsonReader;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.CourierState;
import com.aliunaldi.couriertracking.infrastructure.persistence.entity.Store;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.CourierStateJpaRepository;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.StoreJpaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class StoreLoaderConfig {

    @Bean
    public CommandLineRunner storeAndCourierStateSeeder(
            StoreJpaRepository storeJpaRepository,
            CourierStateJpaRepository courierStateJpaRepository,
            StoresJsonReader reader
    ) {
        log.info("Loading store and courier state seeder...");
        return args -> {
            if (storeJpaRepository.count() > 0) return;

            for (StoresJsonReader.StoreJson s : reader.readStores()) {
                storeJpaRepository.save(
                        new Store(s.name(), s.lat(), s.lng())
                );
            }

            for (long courierId = 1; courierId <= 5; courierId++) {
                if (!courierStateJpaRepository.existsById(courierId)) {
                    courierStateJpaRepository.save(new CourierState(courierId));
                }
            }
        };
    }
}
