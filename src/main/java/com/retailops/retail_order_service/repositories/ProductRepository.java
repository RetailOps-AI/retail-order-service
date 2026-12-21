package com.retailops.retail_order_service.repositories;

import com.retailops.retail_order_service.entities.Product;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository
        extends ReactiveCrudRepository<Product, String> {
}
