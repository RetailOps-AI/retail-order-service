package com.retailops.retail_order_service.dtos.requests;
import jakarta.validation.constraints.*;

public record CreateOrderItemRequest(

        @NotBlank
        @Size(max = 40)
        String productId,

        @NotNull
        @Positive
        Integer quantity

) {}
