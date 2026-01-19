package com.aliunaldi.couriertracking.api;

import com.aliunaldi.couriertracking.api.dto.LocationIngestRequest;
import com.aliunaldi.couriertracking.domain.service.LocationIngestionService;
import com.aliunaldi.couriertracking.infrastructure.idempotency.IdempotencyKeyUtil;
import com.aliunaldi.couriertracking.infrastructure.idempotency.IdempotencyStore;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/couriers")
@RequiredArgsConstructor
public class CourierLocationController {

    private final LocationIngestionService locationIngestionService;
    private final IdempotencyStore idempotencyStore;

    @PostMapping("/{courierId}/locations")
    public ResponseEntity<Void> ingestLocation(@PathVariable Long courierId,
                                               @Valid @RequestBody LocationIngestRequest request) {
        String key = IdempotencyKeyUtil.keyFor(courierId, request.time());
        if (idempotencyStore.isDuplicateAndMark(key)) {
            return ResponseEntity.accepted().build();
        }
        locationIngestionService.ingest(courierId, request);
        return ResponseEntity.ok().build();
    }
}

