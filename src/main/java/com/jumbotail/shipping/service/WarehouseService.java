package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.Product;
import com.jumbotail.shipping.model.Seller;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.SellerRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for finding the nearest warehouse to a seller.
 * The nearest warehouse is determined based on the Haversine distance
 * between the seller's location and all available warehouses.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final SellerRepository sellerRepository;
    private final ProductRepository productRepository;
    private final DistanceService distanceService;

    /**
     * Find the nearest warehouse to a seller for dropping off a product.
     * Results are cached for faster subsequent lookups.
     *
     * @param sellerId  the seller's ID
     * @param productId the product's ID (used to validate seller-product relationship)
     * @return NearestWarehouseResponse containing warehouse ID and location
     * @throws ResourceNotFoundException if seller, product, or no warehouses exist
     */
    @Cacheable(value = "nearestWarehouse", key = "#sellerId + '-' + #productId")
    public NearestWarehouseResponse findNearestWarehouse(Long sellerId, Long productId) {
        log.info("Finding nearest warehouse for sellerId={}, productId={}", sellerId, productId);

        // Validate seller exists
        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new ResourceNotFoundException("Seller", "id", sellerId));

        // Validate product exists and belongs to the seller
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        if (!product.getSeller().getId().equals(sellerId)) {
            throw new ResourceNotFoundException(
                    String.format("Product %d does not belong to Seller %d", productId, sellerId));
        }

        // Get all warehouses
        List<Warehouse> warehouses = warehouseRepository.findAll();
        if (warehouses.isEmpty()) {
            throw new ResourceNotFoundException("No warehouses available in the system");
        }

        // Find the nearest warehouse to the seller's location
        Warehouse nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Warehouse warehouse : warehouses) {
            double distance = distanceService.calculateDistance(
                    seller.getLatitude(), seller.getLongitude(),
                    warehouse.getLatitude(), warehouse.getLongitude()
            );
            if (distance < minDistance) {
                minDistance = distance;
                nearest = warehouse;
            }
        }

        log.info("Nearest warehouse: {} (distance: {} km)", nearest.getName(), minDistance);

        return NearestWarehouseResponse.builder()
                .warehouseId(nearest.getId())
                .warehouseLocation(NearestWarehouseResponse.WarehouseLocationDto.builder()
                        .lat(nearest.getLatitude())
                        .lng(nearest.getLongitude())
                        .build())
                .build();
    }
}
