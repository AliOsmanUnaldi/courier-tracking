package com.aliunaldi.couriertracking.api;

import com.aliunaldi.couriertracking.exception.BusinessException;
import com.aliunaldi.couriertracking.exception.GlobalExceptionHandler;
import com.aliunaldi.couriertracking.domain.service.DistanceQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CourierQueryController.class)
@Import(GlobalExceptionHandler.class)
class CourierQueryControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    DistanceQueryService distanceQueryService;

    @Test
    void getTotalDistance_returns200_withBody() throws Exception {
        when(distanceQueryService.getTotalTravelDistanceKm(7L)).thenReturn(12.34);

        mockMvc.perform(get("/couriers/{courierId}/total-distance", 7L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courierId").value(7))
                .andExpect(jsonPath("$.totalDistanceKm").value(12.34));
    }

    @Test
    void getTotalDistance_whenBusinessException_returns400_withApiErrorResponse() throws Exception {
        when(distanceQueryService.getTotalTravelDistanceKm(99L))
                .thenThrow(new BusinessException("Courier not found"));

        mockMvc.perform(get("/couriers/{courierId}/total-distance", 99L)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                // Handler: new ApiErrorResponse("BUSINESS_ERROR", ex.getMessage())
                .andExpect(jsonPath("$.message").value("Courier not found"));
    }
}
