package com.jumbotail.shipping.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the Shipping Charge API controller.
 * Uses the full Spring context with seeded H2 data.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ShippingChargeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ---- API 2: GET /api/v1/shipping-charge ----

    @Test
    @DisplayName("GET /api/v1/shipping-charge - standard delivery")
    void testGetShippingCharge() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                        .param("warehouseId", "1")
                        .param("customerId", "1")
                        .param("deliverySpeed", "standard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingCharge").isNumber());
    }

    @Test
    @DisplayName("GET /api/v1/shipping-charge - express delivery")
    void testGetShippingChargeExpress() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                        .param("warehouseId", "1")
                        .param("customerId", "1")
                        .param("deliverySpeed", "express"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingCharge").isNumber());
    }

    @Test
    @DisplayName("GET /api/v1/shipping-charge - invalid delivery speed")
    void testGetShippingChargeInvalidSpeed() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                        .param("warehouseId", "1")
                        .param("customerId", "1")
                        .param("deliverySpeed", "superfast"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("GET /api/v1/shipping-charge - warehouse not found")
    void testGetShippingChargeWarehouseNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/shipping-charge")
                        .param("warehouseId", "999")
                        .param("customerId", "1")
                        .param("deliverySpeed", "standard"))
                .andExpect(status().isNotFound());
    }

    // ---- API 3: POST /api/v1/shipping-charge/calculate ----

    @Test
    @DisplayName("POST /api/v1/shipping-charge/calculate - valid request")
    void testCalculateShippingCharge() throws Exception {
        String requestBody = """
                {
                    "sellerId": 1,
                    "customerId": 1,
                    "deliverySpeed": "express",
                    "productId": 1
                }
                """;

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shippingCharge").isNumber())
                .andExpect(jsonPath("$.nearestWarehouse.warehouseId").isNumber())
                .andExpect(jsonPath("$.nearestWarehouse.warehouseLocation.lat").isNumber())
                .andExpect(jsonPath("$.nearestWarehouse.warehouseLocation.long").isNumber());
    }

    @Test
    @DisplayName("POST /api/v1/shipping-charge/calculate - missing sellerId")
    void testCalculateShippingChargeMissingSeller() throws Exception {
        String requestBody = """
                {
                    "customerId": 1,
                    "deliverySpeed": "standard"
                }
                """;

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/shipping-charge/calculate - invalid seller")
    void testCalculateShippingChargeInvalidSeller() throws Exception {
        String requestBody = """
                {
                    "sellerId": 999,
                    "customerId": 1,
                    "deliverySpeed": "standard",
                    "productId": 1
                }
                """;

        mockMvc.perform(post("/api/v1/shipping-charge/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound());
    }
}
