package com.jumbotail.shipping.service;

import com.jumbotail.shipping.dto.ShippingChargeResponse;
import com.jumbotail.shipping.exception.InvalidParameterException;
import com.jumbotail.shipping.exception.ResourceNotFoundException;
import com.jumbotail.shipping.model.Customer;
import com.jumbotail.shipping.model.Product;
import com.jumbotail.shipping.model.Seller;
import com.jumbotail.shipping.model.Warehouse;
import com.jumbotail.shipping.repository.CustomerRepository;
import com.jumbotail.shipping.repository.ProductRepository;
import com.jumbotail.shipping.repository.WarehouseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShippingChargeServiceTest {

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Spy
    private DistanceService distanceService;

    @InjectMocks
    private ShippingChargeService shippingChargeService;

    private Warehouse blrWarehouse;
    private Customer nearCustomer;    // Close to BLR (<100km) — Mini Van
    private Customer mediumCustomer;  // 100-500km — Truck
    private Customer farCustomer;     // >500km — Aeroplane
    private Product product;

    @BeforeEach
    void setUp() {
        blrWarehouse = Warehouse.builder()
                .id(1L).name("BLR_Warehouse")
                .latitude(12.9716).longitude(77.5946)  // Bangalore
                .build();

        nearCustomer = Customer.builder()
                .id(1L).customerId("Cust-Near").name("Near Store")
                .latitude(13.0827).longitude(77.5707)  // ~12 km away
                .build();

        mediumCustomer = Customer.builder()
                .id(2L).customerId("Cust-Med").name("Medium Store")
                .latitude(15.3173).longitude(75.7139)  // ~270 km (Hubli)
                .build();

        farCustomer = Customer.builder()
                .id(3L).customerId("Cust-Far").name("Far Store")
                .latitude(28.7041).longitude(77.1025)  // ~1750 km (Delhi)
                .build();

        Seller seller = Seller.builder()
                .id(1L).name("Test Seller")
                .latitude(12.9716).longitude(77.5946)
                .build();

        product = Product.builder()
                .id(1L).name("Test Product")
                .sellingPrice(500.0).weightKg(10.0)
                .seller(seller)
                .build();
    }

    @Test
    @DisplayName("Mini Van: Short distance (<100km), standard delivery")
    void testMiniVanStandard() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(blrWarehouse));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(nearCustomer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ShippingChargeResponse response = shippingChargeService.calculateShippingCharge(
                1L, 1L, "standard", 1L);

        assertNotNull(response);
        // Charge = 10 (base) + 3 (rate) × distance × 10 (kg)
        assertTrue(response.getShippingCharge() > 10.0,
                "Charge should be > base courier charge of 10");
    }

    @Test
    @DisplayName("Truck: Medium distance (100-500km), standard delivery")
    void testTruckStandard() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(blrWarehouse));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(mediumCustomer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ShippingChargeResponse response = shippingChargeService.calculateShippingCharge(
                1L, 2L, "standard", 1L);

        assertNotNull(response);
        // Should use Truck rate (2 Rs/km/kg)
        // Charge = 10 + 2 × ~270 × 10 = ~5410
        assertTrue(response.getShippingCharge() > 1000,
                "Truck standard charge should be significant for medium distance");
    }

    @Test
    @DisplayName("Aeroplane: Long distance (>500km), standard delivery")
    void testAeroplaneStandard() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(blrWarehouse));
        when(customerRepository.findById(3L)).thenReturn(Optional.of(farCustomer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ShippingChargeResponse response = shippingChargeService.calculateShippingCharge(
                1L, 3L, "standard", 1L);

        assertNotNull(response);
        // Should use Aeroplane rate (1 Rs/km/kg)
        // Charge = 10 + 1 × ~1750 × 10 = ~17510
        assertTrue(response.getShippingCharge() > 10000,
                "Aeroplane standard charge should be large for long distance");
    }

    @Test
    @DisplayName("Express delivery should be more expensive than standard")
    void testExpressMoreExpensive() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(blrWarehouse));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(mediumCustomer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ShippingChargeResponse standardResponse = shippingChargeService.calculateShippingCharge(
                1L, 2L, "standard", 1L);
        ShippingChargeResponse expressResponse = shippingChargeService.calculateShippingCharge(
                1L, 2L, "express", 1L);

        assertTrue(expressResponse.getShippingCharge() > standardResponse.getShippingCharge(),
                "Express should be more expensive than standard");
        // Express extra = 1.2 × 10 = 12 Rs
        double diff = expressResponse.getShippingCharge() - standardResponse.getShippingCharge();
        assertEquals(12.0, diff, 0.01, "Express surcharge should be 1.2 × weight");
    }

    @Test
    @DisplayName("Should throw for invalid delivery speed")
    void testInvalidDeliverySpeed() {
        // No stubbing needed — delivery speed validation occurs before any repository calls
        assertThrows(InvalidParameterException.class,
                () -> shippingChargeService.calculateShippingCharge(1L, 1L, "superfast", null));
    }

    @Test
    @DisplayName("Should throw when warehouse not found")
    void testWarehouseNotFound() {
        when(warehouseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> shippingChargeService.calculateShippingCharge(99L, 1L, "standard", null));
    }

    @Test
    @DisplayName("Should throw when customer not found")
    void testCustomerNotFound() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(blrWarehouse));
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> shippingChargeService.calculateShippingCharge(1L, 99L, "standard", null));
    }

    @Test
    @DisplayName("Default weight should be 1kg when no product specified")
    void testDefaultWeight() {
        when(warehouseRepository.findById(1L)).thenReturn(Optional.of(blrWarehouse));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(mediumCustomer));

        ShippingChargeResponse response = shippingChargeService.calculateShippingCharge(
                1L, 2L, "standard", null);

        assertNotNull(response);
        // With 1kg weight, charge should be much less than with 10kg
        // Charge = 10 + 2 × ~270 × 1 = ~550
        assertTrue(response.getShippingCharge() < 1000,
                "Default 1kg weight should produce lower charge");
    }
}
