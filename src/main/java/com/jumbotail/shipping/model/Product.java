package com.jumbotail.shipping.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a Product sold by a Seller.
 * Includes physical attributes (weight, dimensions) needed for shipping charge calculation.
 */
@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "selling_price", nullable = false)
    private Double sellingPrice;

    /** Weight in kilograms */
    @Column(name = "weight_kg", nullable = false)
    private Double weightKg;

    /** Length in centimeters */
    @Column(name = "dimension_length_cm")
    private Double dimensionLengthCm;

    /** Width in centimeters */
    @Column(name = "dimension_width_cm")
    private Double dimensionWidthCm;

    /** Height in centimeters */
    @Column(name = "dimension_height_cm")
    private Double dimensionHeightCm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private Seller seller;
}
