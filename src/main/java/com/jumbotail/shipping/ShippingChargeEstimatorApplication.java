package com.jumbotail.shipping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Main entry point for the Shipping Charge Estimator application.
 * Enables caching for faster response times on repeated queries.
 */
@SpringBootApplication
@EnableCaching
public class ShippingChargeEstimatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShippingChargeEstimatorApplication.class, args);
    }
}
