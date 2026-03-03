package com.jumbotail.shipping.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Request DTO for the POST /api/v1/shipping-charge/calculate endpoint.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingCalculateRequest {

    @NotNull(message = "sellerId is required")
    private Long sellerId;

    @NotNull(message = "customerId is required")
    private Long customerId;

    @NotNull(message = "deliverySpeed is required (standard or express)")
    private String deliverySpeed;

    /** Optional: specific product ID. If not provided, uses the first product of the seller. */
    private Long productId;
}
