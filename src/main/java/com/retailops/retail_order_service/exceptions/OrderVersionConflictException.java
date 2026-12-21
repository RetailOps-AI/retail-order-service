package com.retailops.retail_order_service.exceptions;

public class OrderVersionConflictException
        extends RuntimeException {

    public OrderVersionConflictException(
            String orderId,
            Long expectedVersion) {

        super(
                "Order version conflict for order: " + orderId +
                        ". Expected version: " + expectedVersion +
                        ". Retrieve the latest order details."
        );
    }
}