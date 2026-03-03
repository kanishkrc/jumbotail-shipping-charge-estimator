package com.jumbotail.shipping.repository;

import com.jumbotail.shipping.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Find a customer by their unique customer ID (e.g., "Cust-123").
     */
    Optional<Customer> findByCustomerId(String customerId);
}
