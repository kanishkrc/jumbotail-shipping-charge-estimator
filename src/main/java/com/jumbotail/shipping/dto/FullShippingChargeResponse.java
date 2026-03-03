package com.jumbotail.shipping.dto;

import lombok.*;

/**
 * Response DTO for the combined shipping charge + nearest warehouse API.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FullShippingChargeResponse {

    private Double shippingCharge;

    private NearestWarehouseResponse nearestWarehouse;
}
