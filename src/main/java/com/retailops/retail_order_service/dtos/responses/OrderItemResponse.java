package com.retailops.retail_order_service.dtos.responses;

import java.math.BigDecimal;

public record OrderItemResponse(

        String orderItemId,
        String productId,
        String name,
        Integer quantity,
        BigDecimal unitPrice

) {}