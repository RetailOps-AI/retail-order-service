package com.retailops.retail_order_service.exceptions;
import com.retailops.retail_order_service.OrderStatus;

public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(OrderStatus currentStatus, OrderStatus newStatus) {
        super("Order status cannot transition from " + currentStatus + " to " + newStatus);
    }
}
