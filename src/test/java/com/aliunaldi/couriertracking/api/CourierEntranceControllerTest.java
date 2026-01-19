package com.aliunaldi.couriertracking.api;

import com.aliunaldi.couriertracking.api.dto.EntranceLogResponse;
import com.aliunaldi.couriertracking.exception.GlobalExceptionHandler;
import com.aliunaldi.couriertracking.domain.service.EntranceLogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CourierEntranceController.class)
@Import(GlobalExceptionHandler.class)
class CourierEntranceControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EntranceLogService entranceLogService;

    @Test
    void getEntrances_returns200_withList() throws Exception {
        List<EntranceLogResponse> response = List.of(
                new EntranceLogResponse(1L, 10L,
                        "Store A", Instant.parse("2026-01-19T10:00:00Z"), 42.0),
                new EntranceLogResponse(1L, 11L,
                        "Store B", Instant.parse("2026-01-19T10:05:00Z"), 80.5)
        );
        when(entranceLogService.getEntranceLogsForCourier(1L)).thenReturn(response);

        mockMvc.perform(get("/couriers/{courierId}/entrances", 1L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courierId").value(1))
                .andExpect(jsonPath("$[0].storeId").value(10))
                .andExpect(jsonPath("$[0].storeName").value("Store A"))
                .andExpect(jsonPath("$[0].distanceMeters").value(42.0))
                .andExpect(jsonPath("$[1].storeId").value(11));
    }

    @Test
    void getEntrances_returns200_withEmptyList() throws Exception {
        when(entranceLogService.getEntranceLogsForCourier(2L)).thenReturn(List.of());

        mockMvc.perform(get("/couriers/{courierId}/entrances", 2L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
