package com.retailops.retail_order_service.dtos.responses;

import java.math.BigDecimal;

public record ProductResponse(

        String productId,

        String name,

        String description,

        BigDecimal price

) {
}