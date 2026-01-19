package com.aliunaldi.couriertracking.domain.application.strategy;

import com.aliunaldi.couriertracking.domain.model.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HaversineDistanceCalculatorTest {

    private final HaversineDistanceCalculator calculator = new HaversineDistanceCalculator();

    @Test
    void shouldReturnZeroWhenFirstPointIsNull() {
        GeoPoint p = new GeoPoint(40.0, 29.0);
        assertEquals(0.0, calculator.distanceMeters(null, p));
    }

    @Test
    void shouldReturnZeroWhenSecondPointIsNull() {
        GeoPoint p = new GeoPoint(40.0, 29.0);
        assertEquals(0.0, calculator.distanceMeters(p, null));
    }

    @Test
    void shouldReturnZeroWhenBothPointsAreNull() {
        assertEquals(0.0, calculator.distanceMeters(null, null));
    }

    @Test
    void shouldReturnZeroWhenPointsAreIdentical() {
        GeoPoint p = new GeoPoint(41.0082, 28.9784);
        assertEquals(0.0, calculator.distanceMeters(p, p));
    }

    @Test
    void shouldCalculateOneDegreeLatitudeDifferenceCorrectly() {
        GeoPoint p1 = new GeoPoint(0.0, 0.0);
        GeoPoint p2 = new GeoPoint(1.0, 0.0);

        double expectedMeters = 111194.9;
        double actualMeters = calculator.distanceMeters(p1, p2);

        assertEquals(expectedMeters, actualMeters, 1.0);
    }
}