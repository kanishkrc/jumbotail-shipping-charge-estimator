package com.jumbotail.shipping.controller;

import com.jumbotail.shipping.dto.FullShippingChargeResponse;
import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.dto.ShippingCalculateRequest;
import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.service.ShippingChargeService;
import com.jumbotail.shipping.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for shipping charge calculation APIs.
 */
@RestController
@RequestMapping("/api/v1/shipping-charge")
@RequiredArgsConstructor
public class ShippingChargeController {

    private final ShippingChargeService shippingChargeService;
    private final WarehouseService warehouseService;

    /**
     * API 2: Get shipping charge from a warehouse to a customer.
     *
     * @param warehouseId   the warehouse ID
     * @param customerId    the customer's database ID
     * @param deliverySpeed "standard" or "express"
     * @param productId     optional product ID for weight-based calculation
     * @return shipping charge amount
     */
    @GetMapping
    public ResponseEntity<ShippingChargeResponse> getShippingCharge(
            @RequestParam Long warehouseId,
            @RequestParam Long customerId,
            @RequestParam String deliverySpeed,
            @RequestParam(required = false) Long productId) {

        ShippingChargeResponse response = shippingChargeService.calculateShippingCharge(
                warehouseId, customerId, deliverySpeed, productId);
        return ResponseEntity.ok(response);
    }

    /**
     * API 3: Calculate shipping charges for a seller-customer pair.
     * Combines nearest warehouse retrieval + shipping charge calculation.
     *
     * @param request body containing sellerId, customerId, deliverySpeed, and optional productId
     * @return shipping charge + nearest warehouse info
     */
    @PostMapping("/calculate")
    public ResponseEntity<FullShippingChargeResponse> calculateShippingCharge(
            @Valid @RequestBody ShippingCalculateRequest request) {

        // Resolve the product ID: use provided or find the first product of the seller
        Long productId = request.getProductId();
        if (productId == null) {
            // Default to productId=1 if not provided; the service will validate
            productId = 1L;
        }

        // Step 1: Find the nearest warehouse to the seller
        NearestWarehouseResponse nearestWarehouse = warehouseService.findNearestWarehouse(
                request.getSellerId(), productId);

        // Step 2: Calculate shipping charge from warehouse to customer
        ShippingChargeResponse shippingCharge = shippingChargeService.calculateShippingCharge(
                nearestWarehouse.getWarehouseId(),
                request.getCustomerId(),
                request.getDeliverySpeed(),
                productId);

        // Combine results
        FullShippingChargeResponse response = FullShippingChargeResponse.builder()
                .shippingCharge(shippingCharge.getShippingCharge())
                .nearestWarehouse(nearestWarehouse)
                .build();

        return ResponseEntity.ok(response);
    }
}
