package com.aliunaldi.couriertracking.api;

import com.aliunaldi.couriertracking.api.dto.LocationIngestRequest;
import com.aliunaldi.couriertracking.domain.service.LocationIngestionService;
import com.aliunaldi.couriertracking.exception.GlobalExceptionHandler;
import com.aliunaldi.couriertracking.infrastructure.idempotency.IdempotencyStore;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CourierLocationController.class)
@Import(GlobalExceptionHandler.class)
class CourierLocationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    LocationIngestionService locationIngestionService;

    @MockitoBean
    IdempotencyStore idempotencyStore;

    @Test
    void ingestLocation_returns202_andCallsService_whenNotDuplicate() throws Exception {
        // Arrange
        LocationIngestRequest req = new LocationIngestRequest(
                Instant.parse("2026-01-19T10:15:30Z"),
                41.015137,
                28.97953
        );

        when(idempotencyStore.isDuplicateAndMark(anyString())).thenReturn(false);

        // Act + Assert
        mockMvc.perform(
                        post("/couriers/{courierId}/locations", 5L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req))
                )
                .andExpect(status().isOk());

        verify(idempotencyStore).isDuplicateAndMark(anyString());

        ArgumentCaptor<LocationIngestRequest> captor = ArgumentCaptor.forClass(LocationIngestRequest.class);
        verify(locationIngestionService).ingest(eq(5L), captor.capture());

        assertThat(captor.getValue().lat()).isEqualTo(41.015137);
        assertThat(captor.getValue().lng()).isEqualTo(28.97953);
        assertThat(captor.getValue().time()).isEqualTo(Instant.parse("2026-01-19T10:15:30Z"));
    }

    @Test
    void ingestLocation_returns202_andDoesNotCallService_whenDuplicate() throws Exception {
        // Arrange
        LocationIngestRequest req = new LocationIngestRequest(
                Instant.parse("2026-01-19T10:15:30Z"),
                41.015137,
                28.97953
        );

        when(idempotencyStore.isDuplicateAndMark(anyString())).thenReturn(true);

        // Act + Assert
        mockMvc.perform(
                        post("/couriers/{courierId}/locations", 5L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(req))
                )
                .andExpect(status().isAccepted());

        verify(idempotencyStore).isDuplicateAndMark(anyString());
        verifyNoInteractions(locationIngestionService);
    }

    @Test
    void ingestLocation_whenBodyInvalid_returns400_withValidationErrors() throws Exception {
        // time is missing => @NotNull violation
        String invalidJson = "{\"lat\":41.0,\"lng\":29.0}";

        mockMvc.perform(
                        post("/couriers/{courierId}/locations", 1L)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                // GlobalExceptionHandler
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message.time").exists());

        verifyNoInteractions(locationIngestionService);
        verifyNoInteractions(idempotencyStore); // validation fail
    }
}
