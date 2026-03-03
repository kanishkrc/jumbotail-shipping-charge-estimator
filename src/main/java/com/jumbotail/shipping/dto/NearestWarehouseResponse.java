package com.jumbotail.shipping.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

/**
 * Response DTO for the nearest warehouse API.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NearestWarehouseResponse {

    private Long warehouseId;

    private WarehouseLocationDto warehouseLocation;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WarehouseLocationDto {

        @JsonProperty("lat")
        private Double lat;

        @JsonProperty("long")
        private Double lng;
    }
}
