package com.retailops.retail_order_service.repositories;


import com.retailops.retail_order_service.dtos.responses.OrderItemResponse;
import com.retailops.retail_order_service.entities.OrderItem;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive
        .ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Flux;

@Repository
public interface OrderItemRepository
        extends ReactiveCrudRepository<OrderItem, String> {

    Flux<OrderItem> findByOrderId(String orderId);

    @Query("""
        SELECT
            oi.order_item_id,
            oi.product_id,
            p.name,
            oi.quantity,
            oi.unit_price
        FROM order_items oi
        INNER JOIN products p
            ON oi.product_id = p.product_id
        WHERE oi.order_id = :orderId
        ORDER BY oi.order_item_id
        """)
    Flux<OrderItemResponse> findOrderItemsWithProductName(
            @Param("orderId") String orderId
    );
}
