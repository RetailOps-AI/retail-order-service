package com.retailops.retail_order_service.services;

import com.retailops.retail_order_service.OrderStatus;
import com.retailops.retail_order_service.dtos.requests.CreateOrderItemRequest;
import com.retailops.retail_order_service.dtos.requests.CreateOrderRequest;
import com.retailops.retail_order_service.dtos.requests.UpdateOrderStatusRequest;
import com.retailops.retail_order_service.dtos.responses.OrderItemResponse;
import com.retailops.retail_order_service.dtos.responses.OrderResponse;
import com.retailops.retail_order_service.dtos.responses.OrderSummaryResponse;
import com.retailops.retail_order_service.entities.Order;
import com.retailops.retail_order_service.entities.OrderItem;
import com.retailops.retail_order_service.exceptions.*;
import com.retailops.retail_order_service.mappers.OrderMapper;
import com.retailops.retail_order_service.repositories.CustomerRepository;
import com.retailops.retail_order_service.repositories.OrderItemRepository;
import com.retailops.retail_order_service.repositories.OrderRepository;
import com.retailops.retail_order_service.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    private final R2dbcEntityTemplate r2dbcEntityTemplate;

    private final OrderMapper orderMapper;

    @Transactional(readOnly = true)
    public Mono<OrderResponse> getOrderById(String orderId) {
        return orderRepository.findById(orderId)
                .switchIfEmpty(
                        Mono.defer(() ->
                                Mono.error(
                                        new OrderNotFoundException(orderId)
                                )
                        )
                )
                .flatMap(order ->
                        orderItemRepository
                                .findOrderItemsWithProductName(orderId)
                                .collectList()
                                .map(items ->
                                        orderMapper.toResponse(order, items)
                                )
                );
    }

    @Transactional(readOnly = true)
    public Mono<List<OrderItemResponse>> getOrderItems(String orderId) {
        return orderRepository.existsById(orderId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(
                                new OrderNotFoundException(orderId)
                        );
                    }
                    return orderItemRepository
                            .findOrderItemsWithProductName(orderId)
                            .collectList();
                });
    }

    @Transactional(readOnly = true)
    public Flux<OrderSummaryResponse> getCustomerOrders(
            String customerId,
            OrderStatus status) {
        return customerRepository.existsById(customerId)
                .flatMapMany(exists -> {
                    if (!exists) {
                        return Flux.error(
                                new CustomerNotFoundException(customerId)
                        );
                    }
                    Flux<Order> orders;
                    if (status == null) {
                        orders = orderRepository
                                .findByCustomerIdOrderByOrderDateDescOrderIdAsc(
                                        customerId
                                );

                    } else {
                        orders = orderRepository
                                .findByCustomerIdAndStatusOrderByOrderDateDescOrderIdAsc(
                                        customerId,
                                        status
                                );
                    }
                    return orders.map(orderMapper::toSummaryResponse);
                });
    }

    @Transactional
    public Mono<OrderResponse> createOrder(CreateOrderRequest request) {
        return Mono.defer(() -> {
            validateDuplicateProducts(request);
            return customerRepository.existsById(request.customerId())
                    .flatMap(exists -> {
                        if (!exists) {
                            return Mono.error(
                                    new CustomerNotFoundException(
                                            request.customerId()
                                    )
                            );
                        }
                        String orderId = "ORD-" + UUID.randomUUID();
                        return Flux.fromIterable(request.items())
                                .concatMap(item ->
                                        prepareOrderItem(orderId, item)
                                )
                                .collectList()
                                .flatMap(preparedItems ->
                                        saveOrderAndItems(
                                                orderId,
                                                request.customerId(),
                                                preparedItems
                                        )
                                );
                    });
        });
    }

    private record PreparedOrderItem(OrderItem entity, String productName) {}

    private Mono<PreparedOrderItem> prepareOrderItem(String orderId, CreateOrderItemRequest requestItem) {
        return productRepository.findById(requestItem.productId())
                .switchIfEmpty(
                        Mono.error(
                                new ProductNotFoundException(
                                        requestItem.productId()
                                )
                        )
                ).map(product -> {
                    OrderItem orderItem = OrderItem.builder()
                            .orderItemId("ITM-" + UUID.randomUUID())
                            .orderId(orderId)
                            .productId(product.getProductId())
                            .quantity(requestItem.quantity())
                            .unitPrice(product.getPrice())
                            .build();

                    return new PreparedOrderItem(
                            orderItem,
                            product.getName()
                    );
                });
    }

    private Mono<OrderResponse> saveOrderAndItems(
            String orderId,
            String customerId,
            List<PreparedOrderItem> preparedItems) {
        BigDecimal totalAmount = preparedItems.stream()
                .map(PreparedOrderItem::entity)
                .map(item ->
                        item.getUnitPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity())
                        )
                )
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal maxAmount = new BigDecimal("9999999999.99");
        if (totalAmount.compareTo(maxAmount) > 0) {
            return Mono.error(new InvalidRequestException(
                            "Total amount exceeds allowed limit"
                    )
            );
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS);
        Order order = Order.builder()
                .orderId(orderId)
                .customerId(customerId)
                .orderDate(now)
                .status(OrderStatus.PENDING)
                .totalAmount(totalAmount)
                .currency("USD")
                .updatedAt(now)
                .build();

        return r2dbcEntityTemplate.insert(order)
                .flatMap(savedOrder ->
                        Flux.fromIterable(preparedItems)
                                .concatMap(preparedItem ->
                                        r2dbcEntityTemplate
                                                .insert(preparedItem.entity())
                                                .map(savedItem ->
                                                        new OrderItemResponse(
                                                                savedItem.getOrderItemId(),
                                                                savedItem.getProductId(),
                                                                preparedItem.productName(),
                                                                savedItem.getQuantity(),
                                                                savedItem.getUnitPrice()
                                                        )
                                                )
                                )
                                .collectList()
                                .map(savedItems ->
                                        orderMapper.toResponse(
                                                savedOrder,
                                                savedItems
                                        )
                                )
                );
    }

    private void validateDuplicateProducts(CreateOrderRequest request) {
        Set<String> productIds = new HashSet<>();
        for (CreateOrderItemRequest item : request.items()) {
            if (!productIds.add(item.productId())) {
                throw new InvalidRequestException(
                        "Duplicate product ID: " + item.productId()
                );
            }
        }
    }

    @Transactional
    public Mono<OrderResponse> updateOrderStatus(String orderId, UpdateOrderStatusRequest request) {
        return orderRepository.findById(orderId)
                .switchIfEmpty(
                        Mono.error(
                                new OrderNotFoundException(orderId)
                        )
                )
                .flatMap(order -> {
                    // Step 1: Validate expected version
                    if (!Objects.equals(order.getVersion(), request.expectedVersion())) {
                        return Mono.error(
                                new OrderVersionConflictException(
                                        orderId,
                                        request.expectedVersion()
                                )
                        );
                    }
                    // Step 2: Validate status transition
                    if (!order.getStatus().canTransitionTo(request.status())) {
                        return Mono.error(
                                new InvalidOrderStatusTransitionException(
                                        order.getStatus(),
                                        request.status()
                                )
                        );
                    }
                    // Step 3: Perform version-conditional update
                    return orderRepository.updateOrderStatus(orderId, order.getStatus().name(), request.status().name(), request.expectedVersion())
                            .flatMap(rowsUpdated -> {
                                // Step 4: Detect concurrent modification
                                if (rowsUpdated == 0) {
                                    return Mono.error(
                                            new OrderVersionConflictException(
                                                    orderId,
                                                    request.expectedVersion()
                                            )
                                    );
                                }
                                // Step 5: Retrieve complete updated order
                                return getOrderById(orderId);
                            });
                });
    }
}
