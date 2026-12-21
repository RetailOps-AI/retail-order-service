package com.retailops.retail_order_service.exceptions;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(String id) {
        super("Customer not found with ID: " + id);
    }
}
