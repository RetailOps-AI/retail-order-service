package com.retailops.retail_order_service.dtos.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateOrderRequest(

        @NotBlank
        @Size(max = 40)
        String customerId,

        @NotEmpty
        @Size(max = 100)
        List<@NotNull @Valid CreateOrderItemRequest> items

) {}
