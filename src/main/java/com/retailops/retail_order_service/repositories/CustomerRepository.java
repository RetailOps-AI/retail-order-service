package com.retailops.retail_order_service.repositories;

import com.retailops.retail_order_service.entities.Customer;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Mono;

public interface CustomerRepository extends ReactiveCrudRepository<Customer, String> {

    @Modifying
    @Query("""
            INSERT INTO customers (customer_id, name, email)
            VALUES (:customerId, :name, :email)
            ON CONFLICT DO NOTHING
            """)
    Mono<Integer> insertCustomer(
            @Param("customerId") String customerId,
            @Param("name") String name,
            @Param("email") String email
    );
}
