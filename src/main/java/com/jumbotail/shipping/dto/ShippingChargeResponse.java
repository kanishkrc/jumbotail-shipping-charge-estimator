package com.jumbotail.shipping.dto;

import lombok.*;

/**
 * Response DTO for the shipping charge API (simple version).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingChargeResponse {

    private Double shippingCharge;
}
