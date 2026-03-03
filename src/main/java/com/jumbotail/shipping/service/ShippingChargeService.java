package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.exception.InvalidParameterException;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.Customer;
import com.jumbotail.shipping.model.Product;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.repository.CustomerRepository;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Service for calculating shipping charges based on distance,
 * transport mode, product weight, and delivery speed.
 *
 * <p>Transport modes and rates:</p>
 * <ul>
 *   <li>Aeroplane (>500 km): 1 Rs/km/kg</li>
 *   <li>Truck (100-500 km): 2 Rs/km/kg</li>
 *   <li>Mini Van (0-100 km): 3 Rs/km/kg</li>
 * </ul>
 *
 * <p>Delivery speeds:</p>
 * <ul>
 *   <li>Standard: Rs 10 base + calculated shipping charge</li>
 *   <li>Express: Rs 10 base + Rs 1.2/kg extra + calculated shipping charge</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ShippingChargeService {

    private static final double STANDARD_COURIER_CHARGE = 10.0;
    private static final double EXPRESS_EXTRA_PER_KG = 1.2;

    // Transport mode rate (Rs per km per kg)
    private static final double AEROPLANE_RATE = 1.0;
    private static final double TRUCK_RATE = 2.0;
    private static final double MINI_VAN_RATE = 3.0;

    // Distance thresholds (km)
    private static final double AEROPLANE_THRESHOLD = 500.0;
    private static final double TRUCK_THRESHOLD = 100.0;

    private final WarehouseRepository warehouseRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final DistanceService distanceService;

    /**
     * Calculate shipping charge from a warehouse to a customer.
     *
     * @param warehouseId   the warehouse ID
     * @param customerId    the customer's database ID
     * @param deliverySpeed "standard" or "express"
     * @param productId     optional product ID for weight-based calculation;
     *                      if null, defaults to 1 kg
     * @return ShippingChargeResponse with the total charge
     */
    @Cacheable(value = "shippingCharge",
            key = "#warehouseId + '-' + #customerId + '-' + #deliverySpeed + '-' + #productId")
    public ShippingChargeResponse calculateShippingCharge(
            Long warehouseId, Long customerId, String deliverySpeed, Long productId) {

        log.info("Calculating shipping: warehouseId={}, customerId={}, speed={}, productId={}",
                warehouseId, customerId, deliverySpeed, productId);

        // Validate delivery speed
        if (deliverySpeed == null || deliverySpeed.isBlank()) {
            throw new InvalidParameterException("deliverySpeed is required (standard or express)");
        }
        String speed = deliverySpeed.trim().toLowerCase();
        if (!speed.equals("standard") && !speed.equals("express")) {
            throw new InvalidParameterException(
                    "Invalid deliverySpeed: '" + deliverySpeed + "'. Must be 'standard' or 'express'");
        }

        // Lookup warehouse
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", warehouseId));

        // Lookup customer
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId));

        // Get product weight (default to 1 kg if no product specified)
        double weightKg = 1.0;
        if (productId != null) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));
            weightKg = product.getWeightKg();
        }

        // Calculate distance from warehouse to customer
        double distanceKm = distanceService.calculateDistance(
                warehouse.getLatitude(), warehouse.getLongitude(),
                customer.getLatitude(), customer.getLongitude()
        );

        log.info("Distance: {} km, Weight: {} kg", distanceKm, weightKg);

        // Determine transport mode and rate
        double ratePerKmPerKg = determineTransportRate(distanceKm);
        String transportMode = determineTransportMode(distanceKm);
        log.info("Transport mode: {} (rate: {} Rs/km/kg)", transportMode, ratePerKmPerKg);

        // Calculate base shipping charge: rate × distance × weight
        double baseShippingCharge = ratePerKmPerKg * distanceKm * weightKg;

        // Apply delivery speed surcharges
        double totalCharge = STANDARD_COURIER_CHARGE + baseShippingCharge;
        if (speed.equals("express")) {
            double expressExtra = EXPRESS_EXTRA_PER_KG * weightKg;
            totalCharge += expressExtra;
            log.info("Express surcharge: {} Rs", expressExtra);
        }

        // Round to 2 decimal places
        totalCharge = roundToTwoDecimals(totalCharge);
        log.info("Total shipping charge: {} Rs", totalCharge);

        return ShippingChargeResponse.builder()
                .shippingCharge(totalCharge)
                .build();
    }

    /**
     * Overloaded method to calculate shipping charge using customer's string ID.
     */
    public ShippingChargeResponse calculateShippingChargeByCustomerStringId(
            Long warehouseId, String customerStringId, String deliverySpeed, Long productId) {

        Customer customer = customerRepository.findByCustomerId(customerStringId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "customerId", customerStringId));

        return calculateShippingCharge(warehouseId, customer.getId(), deliverySpeed, productId);
    }

    /**
     * Determine the transport rate based on distance.
     */
    private double determineTransportRate(double distanceKm) {
        if (distanceKm > AEROPLANE_THRESHOLD) {
            return AEROPLANE_RATE;
        } else if (distanceKm > TRUCK_THRESHOLD) {
            return TRUCK_RATE;
        } else {
            return MINI_VAN_RATE;
        }
    }

    /**
     * Determine the transport mode name based on distance.
     */
    private String determineTransportMode(double distanceKm) {
        if (distanceKm > AEROPLANE_THRESHOLD) {
            return "Aeroplane";
        } else if (distanceKm > TRUCK_THRESHOLD) {
            return "Truck";
        } else {
            return "Mini Van";
        }
    }

    /**
     * Round a value to 2 decimal places.
     */
    private double roundToTwoDecimals(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
