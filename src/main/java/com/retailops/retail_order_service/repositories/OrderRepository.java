package com.retailops.retail_order_service.repositories;

import com.retailops.retail_order_service.OrderStatus;
import com.retailops.retail_order_service.entities.Order;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive
        .ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface OrderRepository
        extends ReactiveCrudRepository<Order, String> {
    Flux<Order> findByCustomerIdOrderByOrderDateDescOrderIdAsc(
            String customerId
    );

    Flux<Order> findByCustomerIdAndStatusOrderByOrderDateDescOrderIdAsc(
            String customerId,
            OrderStatus status
    );

    @Modifying
    @Query("""
    UPDATE orders
    SET status = :newStatus,
        version = version + 1,
        updated_at = NOW()
    WHERE order_id = :orderId
      AND version = :expectedVersion
      AND status = :currentStatus
    """)
    Mono<Integer> updateOrderStatus(@Param("orderId") String orderId, @Param("currentStatus") String currentStatus, @Param("newStatus") String newStatus, @Param("expectedVersion") Long expectedVersion);
}
