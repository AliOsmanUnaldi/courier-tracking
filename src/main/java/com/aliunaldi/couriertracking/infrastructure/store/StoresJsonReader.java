package com.aliunaldi.couriertracking.infrastructure.store;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StoresJsonReader {
    public record StoreJson(String name, double lat, double lng) {}

    private final ObjectMapper objectMapper;

    public List<StoreJson> readStores() {
        try (InputStream is = new ClassPathResource("stores.json").getInputStream()) {
            return objectMapper.readValue(is, new TypeReference<>() {});
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read stores.json", e);
        }
    }
}
