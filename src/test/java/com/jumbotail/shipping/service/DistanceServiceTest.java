package com.jumbotail.shipping.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Haversine distance calculation.
 */
class DistanceServiceTest {

    private final DistanceService distanceService = new DistanceService();

    @Test
    @DisplayName("Distance between same point should be 0")
    void testSamePoint() {
        double distance = distanceService.calculateDistance(12.9716, 77.5946, 12.9716, 77.5946);
        assertEquals(0.0, distance, 0.01);
    }

    @Test
    @DisplayName("Distance between Bangalore and Mumbai should be ~845 km")
    void testBangaloreToMumbai() {
        // Bangalore: 12.9716, 77.5946
        // Mumbai: 19.0760, 72.8777
        double distance = distanceService.calculateDistance(12.9716, 77.5946, 19.0760, 72.8777);
        // Known distance is approximately 845 km
        assertTrue(distance > 800 && distance < 900,
                "Distance should be between 800-900 km but was " + distance);
    }

    @Test
    @DisplayName("Distance between Delhi and Chennai should be ~1750 km")
    void testDelhiToChennai() {
        // Delhi: 28.7041, 77.1025
        // Chennai: 13.0827, 80.2707
        double distance = distanceService.calculateDistance(28.7041, 77.1025, 13.0827, 80.2707);
        assertTrue(distance > 1700 && distance < 1800,
                "Distance should be between 1700-1800 km but was " + distance);
    }

    @Test
    @DisplayName("Short distance within a city should be small")
    void testShortDistance() {
        // Two points ~5 km apart in Bangalore
        double distance = distanceService.calculateDistance(12.9716, 77.5946, 12.9350, 77.6240);
        assertTrue(distance < 10,
                "Within-city distance should be < 10 km but was " + distance);
    }

    @Test
    @DisplayName("Distance should be symmetric (A to B == B to A)")
    void testSymmetric() {
        double distAB = distanceService.calculateDistance(12.9716, 77.5946, 19.0760, 72.8777);
        double distBA = distanceService.calculateDistance(19.0760, 72.8777, 12.9716, 77.5946);
        assertEquals(distAB, distBA, 0.001);
    }
}
