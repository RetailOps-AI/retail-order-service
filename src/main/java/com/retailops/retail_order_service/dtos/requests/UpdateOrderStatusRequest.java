package com.retailops.retail_order_service.dtos.requests;

import com.retailops.retail_order_service.OrderStatus;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateOrderStatusRequest(@NotNull OrderStatus status, @NotNull @PositiveOrZero Long expectedVersion) {}