package com.aliunaldi.couriertracking.domain.service.impl;

import com.aliunaldi.couriertracking.infrastructure.persistence.entity.CourierState;
import com.aliunaldi.couriertracking.infrastructure.persistence.repository.CourierStateJpaRepository;
import com.aliunaldi.couriertracking.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DistanceQueryServiceImplTest {

    @Mock
    private CourierStateJpaRepository courierStateJpaRepository;

    @InjectMocks
    private DistanceQueryServiceImpl distanceQueryService;

    @Test
    void shouldReturnTotalDistanceInKm_WhenCourierExists() throws BusinessException {
        Long courierId = 1L;
        CourierState state = new CourierState(courierId);
        state.setTotalDistanceMeters(2500.0);

        when(courierStateJpaRepository.findById(courierId)).thenReturn(Optional.of(state));

        Double result = distanceQueryService.getTotalTravelDistanceKm(courierId);

        assertEquals(2.5, result);
    }

    @Test
    void shouldThrowException_WhenCourierNotFound() {
        Long courierId = 1L;

        when(courierStateJpaRepository.findById(courierId)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> distanceQueryService.getTotalTravelDistanceKm(courierId));
    }

    @Test
    void shouldReturnZero_WhenTotalDistanceIsZero() throws BusinessException {
        Long courierId = 1L;
        CourierState state = new CourierState(courierId);
        state.setTotalDistanceMeters(0.0);

        when(courierStateJpaRepository.findById(courierId)).thenReturn(Optional.of(state));

        Double result = distanceQueryService.getTotalTravelDistanceKm(courierId);

        assertEquals(0.0, result);
    }
}