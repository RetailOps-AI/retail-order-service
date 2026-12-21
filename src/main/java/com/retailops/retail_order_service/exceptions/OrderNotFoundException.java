package com.retailops.retail_order_service.exceptions;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String orderId) {
        super("Order not found with ID: " + orderId);
    }
}
