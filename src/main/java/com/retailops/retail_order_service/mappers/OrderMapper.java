package com.retailops.retail_order_service.mappers;
import com.retailops.retail_order_service.dtos.responses.OrderItemResponse;
import com.retailops.retail_order_service.dtos.responses.OrderResponse;
import com.retailops.retail_order_service.dtos.responses.OrderSummaryResponse;
import com.retailops.retail_order_service.entities.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toResponse(
            Order order,
            List<OrderItemResponse> items) {

        return new OrderResponse(
                order.getOrderId(),
                order.getCustomerId(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getVersion(),
                items
        );
    }

    public OrderSummaryResponse toSummaryResponse(Order order) {

        return new OrderSummaryResponse(
                order.getOrderId(),
                order.getCustomerId(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getVersion()
        );
    }
}