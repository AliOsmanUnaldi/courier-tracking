package com.aliunaldi.couriertracking.api;

import com.aliunaldi.couriertracking.api.dto.EntranceLogResponse;
import com.aliunaldi.couriertracking.domain.service.EntranceLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/couriers")
@RequiredArgsConstructor
@Validated
public class CourierEntranceController {

    private final EntranceLogService entranceLogService;

    @GetMapping("/{courierId}/entrances")
    public ResponseEntity<List<EntranceLogResponse>> getEntrances(@PathVariable Long courierId) {
        return ResponseEntity.ok(entranceLogService.getEntranceLogsForCourier(courierId));
    }
}
