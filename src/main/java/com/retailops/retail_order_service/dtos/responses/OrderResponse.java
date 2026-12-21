package com.retailops.retail_order_service.dtos.responses;

import com.retailops.retail_order_service.OrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(

        String orderId,
        String customerId,
        OffsetDateTime orderDate,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        Long version,
        List<OrderItemResponse> items

) {}
