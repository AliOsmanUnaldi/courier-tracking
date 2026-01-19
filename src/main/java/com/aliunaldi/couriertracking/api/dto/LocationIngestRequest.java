package com.aliunaldi.couriertracking.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;

public record LocationIngestRequest (@NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant time,
                                     @NotNull @DecimalMin("-90") @DecimalMax("90") Double lat,
                                     @NotNull @DecimalMin("-180") @DecimalMax("180") Double lng) {
}
