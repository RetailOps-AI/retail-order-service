package com.retailops.retail_order_service.exceptions;

public class ProductNotFoundException
        extends RuntimeException {

    public ProductNotFoundException(String productId) {

        super("Product not found with ID: " + productId);
    }
}
