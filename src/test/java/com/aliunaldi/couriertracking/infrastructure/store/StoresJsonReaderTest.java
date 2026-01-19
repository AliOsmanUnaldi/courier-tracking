package com.aliunaldi.couriertracking.infrastructure.store;

import com.aliunaldi.couriertracking.infrastructure.store.StoresJsonReader.StoreJson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoresJsonReaderTest {

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private StoresJsonReader storesJsonReader;

    @Test
    void shouldReadStores_WhenFileExists() {
        List<StoreJson> expectedStores = List.of(
                new StoreJson("Test Store", 40.0, 29.0)
        );

        when(objectMapper.readValue(any(InputStream.class),
                ArgumentMatchers.<TypeReference<List<StoreJson>>>any()))
                .thenReturn(expectedStores);

        List<StoreJson> result = storesJsonReader.readStores();

        assertEquals(1, result.size());
        assertEquals("Test Store", result.get(0).name());
    }

    @Test
    void shouldThrowIllegalStateException_WhenParsingFails() {
        when(objectMapper.readValue(any(InputStream.class),
                ArgumentMatchers.<TypeReference<List<StoreJson>>>any()))
                .thenThrow(new RuntimeException("Parsing failed"));

        assertThrows(IllegalStateException.class, () -> storesJsonReader.readStores());
    }
}