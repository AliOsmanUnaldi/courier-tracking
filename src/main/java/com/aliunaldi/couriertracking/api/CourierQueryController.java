package com.aliunaldi.couriertracking.api;

import com.aliunaldi.couriertracking.api.dto.TotalDistanceResponse;
import com.aliunaldi.couriertracking.exception.BusinessException;
import com.aliunaldi.couriertracking.domain.service.DistanceQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/couriers")
@RequiredArgsConstructor
@Validated
public class CourierQueryController {

    private final DistanceQueryService distanceQueryService;

    @GetMapping("/{courierId}/total-distance")
    public ResponseEntity<TotalDistanceResponse> getTotalDistance(@PathVariable Long courierId)
            throws BusinessException {
        Double totalKm = distanceQueryService.getTotalTravelDistanceKm(courierId);
        return ResponseEntity.ok(new TotalDistanceResponse(courierId, totalKm));
    }
}
