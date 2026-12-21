package com.retailops.retail_order_service.dtos.responses;


import com.retailops.retail_order_service.OrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record OrderSummaryResponse(
        String orderId,
        String customerId,
        OffsetDateTime orderDate,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        Long version
) {}