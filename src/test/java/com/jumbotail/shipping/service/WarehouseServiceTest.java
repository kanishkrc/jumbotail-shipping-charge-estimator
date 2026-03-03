package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.NearestWarehouseResponse;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.Product;
import com.jumbotail.shipping.model.Seller;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.SellerRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private SellerRepository sellerRepository;

    @Mock
    private ProductRepository productRepository;

    @Spy
    private DistanceService distanceService;

    @InjectMocks
    private WarehouseService warehouseService;

    private Seller seller;
    private Product product;
    private Warehouse blrWarehouse;
    private Warehouse mumbWarehouse;

    @BeforeEach
    void setUp() {
        seller = Seller.builder()
                .id(1L).name("Test Seller")
                .latitude(12.9716).longitude(77.5946)  // Bangalore
                .build();

        product = Product.builder()
                .id(1L).name("Test Product")
                .sellingPrice(100.0).weightKg(5.0)
                .seller(seller)
                .build();

        blrWarehouse = Warehouse.builder()
                .id(1L).name("BLR_Warehouse")
                .latitude(12.99999).longitude(77.923273)  // Near Bangalore
                .build();

        mumbWarehouse = Warehouse.builder()
                .id(2L).name("MUMB_Warehouse")
                .latitude(19.07283).longitude(72.882729)  // Mumbai
                .build();
    }

    @Test
    @DisplayName("Should return nearest warehouse for a Bangalore-based seller")
    void testFindNearestWarehouse() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(warehouseRepository.findAll()).thenReturn(Arrays.asList(blrWarehouse, mumbWarehouse));

        NearestWarehouseResponse response = warehouseService.findNearestWarehouse(1L, 1L);

        assertNotNull(response);
        assertEquals(1L, response.getWarehouseId());  // BLR is closer
        assertEquals(blrWarehouse.getLatitude(), response.getWarehouseLocation().getLat());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when seller not found")
    void testSellerNotFound() {
        when(sellerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> warehouseService.findNearestWarehouse(99L, 1L));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when product not found")
    void testProductNotFound() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> warehouseService.findNearestWarehouse(1L, 99L));
    }

    @Test
    @DisplayName("Should throw when product doesn't belong to seller")
    void testProductDoesNotBelongToSeller() {
        Seller otherSeller = Seller.builder().id(2L).name("Other").latitude(0.0).longitude(0.0).build();
        Product otherProduct = Product.builder()
                .id(2L).name("Other Product").sellingPrice(50.0).weightKg(1.0)
                .seller(otherSeller).build();

        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(productRepository.findById(2L)).thenReturn(Optional.of(otherProduct));

        assertThrows(ResourceNotFoundException.class,
                () -> warehouseService.findNearestWarehouse(1L, 2L));
    }

    @Test
    @DisplayName("Should throw when no warehouses exist")
    void testNoWarehousesAvailable() {
        when(sellerRepository.findById(1L)).thenReturn(Optional.of(seller));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(warehouseRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class,
                () -> warehouseService.findNearestWarehouse(1L, 1L));
    }
}
