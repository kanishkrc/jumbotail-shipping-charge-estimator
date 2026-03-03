# E-Commerce Shipping Charge Estimator

A Spring Boot REST API application for calculating shipping charges in a B2B e-commerce marketplace connecting Kirana stores with sellers via warehouses.

## Tech Stack

- **Java 17** + **Spring Boot 3.2.3**
- **Spring Data JPA** + **H2** (in-memory database, auto-seeded)
- **Spring Cache** + **Caffeine** (10-min TTL caching)
- **Maven** build tool
- **JUnit 5** + **Mockito** for testing

## How to Run

### Prerequisites
- Java 17+ installed
- Maven 3.6+ installed

### Start the Application
```bash
cd d:\Projects\jumbotail_assign
mvn spring-boot:run
```
The server starts at **http://localhost:8080**.

### Run Tests
```bash
mvn test
```

### H2 Database Console
Access at: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:shippingdb`
- Username: `sa`
- Password: *(empty)*

---

## API Endpoints

### 1. Get Nearest Warehouse for a Seller

**GET** `/api/v1/warehouse/nearest`

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| sellerId  | Long | Yes      | Seller's ID |
| productId | Long | Yes      | Product's ID |

**Example:**
```
GET /api/v1/warehouse/nearest?sellerId=1&productId=1
```

**Response:**
```json
{
  "warehouseId": 1,
  "warehouseLocation": {
    "lat": 12.99999,
    "long": 77.923273
  }
}
```

---

### 2. Get Shipping Charge (Warehouse → Customer)

**GET** `/api/v1/shipping-charge`

| Parameter     | Type   | Required | Description |
|---------------|--------|----------|-------------|
| warehouseId   | Long   | Yes      | Warehouse ID |
| customerId    | Long   | Yes      | Customer's DB ID |
| deliverySpeed | String | Yes      | `standard` or `express` |
| productId     | Long   | No       | Product ID (defaults to 1kg weight) |

**Example:**
```
GET /api/v1/shipping-charge?warehouseId=1&customerId=3&deliverySpeed=standard&productId=2
```

**Response:**
```json
{
  "shippingCharge": 150.00
}
```

---

### 3. Calculate Full Shipping Charge (Seller + Customer)

**POST** `/api/v1/shipping-charge/calculate`

**Request Body:**
```json
{
  "sellerId": 1,
  "customerId": 1,
  "deliverySpeed": "express",
  "productId": 1
}
```

**Response:**
```json
{
  "shippingCharge": 180.00,
  "nearestWarehouse": {
    "warehouseId": 1,
    "warehouseLocation": {
      "lat": 12.99999,
      "long": 77.923273
    }
  }
}
```

---

## Shipping Charge Calculation Logic

### Transport Modes (by distance)

| Mode      | Distance    | Rate (Rs/km/kg) |
|-----------|-------------|------------------|
| Aeroplane | > 500 km    | 1                |
| Truck     | 100–500 km  | 2                |
| Mini Van  | 0–100 km    | 3                |

### Delivery Speeds

| Speed    | Formula |
|----------|---------|
| Standard | Rs 10 base + (rate × distance × weight) |
| Express  | Rs 10 base + Rs 1.2/kg extra + (rate × distance × weight) |

### Distance Calculation
Uses the **Haversine formula** to compute great-circle distance between latitude/longitude coordinates.

---

## Project Structure

```
src/main/java/com/jumbotail/shipping/
├── ShippingChargeEstimatorApplication.java   # Main entry point
├── config/
│   └── CacheConfig.java                      # Caffeine cache setup
├── controller/
│   ├── WarehouseController.java              # API 1
│   └── ShippingChargeController.java         # APIs 2 & 3
├── dto/
│   ├── NearestWarehouseResponse.java
│   ├── ShippingChargeResponse.java
│   ├── FullShippingChargeResponse.java
│   └── ShippingCalculateRequest.java
├── exception/
│   ├── GlobalExceptionHandler.java           # @ControllerAdvice
│   ├── ResourceNotFoundException.java
│   ├── InvalidParameterException.java
│   └── ErrorResponse.java
├── model/
│   ├── Customer.java
│   ├── Seller.java
│   ├── Product.java
│   └── Warehouse.java
├── repository/
│   ├── CustomerRepository.java
│   ├── SellerRepository.java
│   ├── ProductRepository.java
│   └── WarehouseRepository.java
└── service/
    ├── DistanceService.java                  # Haversine formula
    ├── WarehouseService.java                 # Nearest warehouse logic
    └── ShippingChargeService.java            # Charge computation
```

## Seeded Data

The application auto-seeds sample data on startup:
- **5 Warehouses**: BLR, Mumbai, Delhi, Chennai, Kolkata
- **3 Sellers**: Nestle, Rice, Sugar (with locations)
- **3 Products**: Maggie 500g, Rice 10Kg, Sugar 25Kg
- **5 Customers**: Stores across India
