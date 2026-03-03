-- =============================================
-- Seed Data for Shipping Charge Estimator
-- =============================================

-- Warehouses
INSERT INTO warehouse (id, name, latitude, longitude) VALUES (1, 'BLR_Warehouse', 12.99999, 77.923273);
INSERT INTO warehouse (id, name, latitude, longitude) VALUES (2, 'MUMB_Warehouse', 19.07283, 72.882729);
INSERT INTO warehouse (id, name, latitude, longitude) VALUES (3, 'DEL_Warehouse', 28.70406, 77.10249);
INSERT INTO warehouse (id, name, latitude, longitude) VALUES (4, 'CHN_Warehouse', 13.08268, 80.27072);
INSERT INTO warehouse (id, name, latitude, longitude) VALUES (5, 'KOL_Warehouse', 22.57264, 88.36389);

-- Sellers
INSERT INTO seller (id, name, latitude, longitude) VALUES (1, 'Nestle Seller', 12.97194, 77.59369);
INSERT INTO seller (id, name, latitude, longitude) VALUES (2, 'Rice Seller', 19.07609, 72.87726);
INSERT INTO seller (id, name, latitude, longitude) VALUES (3, 'Sugar Seller', 28.63576, 77.22445);

-- Products (linked to sellers)
INSERT INTO product (id, name, selling_price, weight_kg, dimension_length_cm, dimension_width_cm, dimension_height_cm, seller_id)
VALUES (1, 'Maggie 500g Packet', 10.00, 0.5, 10, 10, 10, 1);

INSERT INTO product (id, name, selling_price, weight_kg, dimension_length_cm, dimension_width_cm, dimension_height_cm, seller_id)
VALUES (2, 'Rice Bag 10Kg', 500.00, 10.0, 100, 80, 50, 2);

INSERT INTO product (id, name, selling_price, weight_kg, dimension_length_cm, dimension_width_cm, dimension_height_cm, seller_id)
VALUES (3, 'Sugar Bag 25kg', 700.00, 25.0, 100, 90, 60, 3);

-- Customers (Kirana Stores)
INSERT INTO customer (id, customer_id, name, phone_number, latitude, longitude) VALUES (1, 'Cust-123', 'Shree Kirana Store', '9847******', 11.232, 23.445495);
INSERT INTO customer (id, customer_id, name, phone_number, latitude, longitude) VALUES (2, 'Cust-124', 'Andheri Mini Mart', '9101******', 17.232, 33.445495);
INSERT INTO customer (id, customer_id, name, phone_number, latitude, longitude) VALUES (3, 'Cust-125', 'Delhi Superstore', '9876******', 28.644, 77.216);
INSERT INTO customer (id, customer_id, name, phone_number, latitude, longitude) VALUES (4, 'Cust-126', 'Chennai Kirana', '9765******', 13.067, 80.237);
INSERT INTO customer (id, customer_id, name, phone_number, latitude, longitude) VALUES (5, 'Cust-127', 'Kolkata Bazaar', '9654******', 22.565, 88.367);
