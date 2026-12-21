package com.retailops.retail_order_service.controllers;

import com.retailops.retail_order_service.dtos.requests.CreateOrderRequest;
import com.retailops.retail_order_service.dtos.requests.UpdateOrderStatusRequest;
import com.retailops.retail_order_service.dtos.responses.OrderItemResponse;
import com.retailops.retail_order_service.dtos.responses.OrderResponse;
import com.retailops.retail_order_service.services.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(
        name = "Orders",
        description = "Order management and lifecycle APIs"
)
public class OrderController {

    private final OrderService orderService;

    // O1 - Retrieve order details

    @Operation(
            summary = "O1 - Retrieve order details",
            description = "Returns an order with all its line items.",
            operationId = "getOrderById"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Order retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found",
                    content = @Content
            )
    })
    @GetMapping("/{orderId}")
    public Mono<OrderResponse> getOrderById(@PathVariable("orderId") String orderId) {
        return orderService.getOrderById(orderId);
    }

    // O4 - Retrieve order items

    @Operation(
            summary = "O4 - Retrieve order items",
            description = "Returns all line items of an existing order.",
            operationId = "getOrderItems"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Order items retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found",
                    content = @Content
            )
    })
    @GetMapping("/{orderId}/items")
    public Mono<List<OrderItemResponse>> getOrderItems(
            @PathVariable("orderId") String orderId) {

        return orderService.getOrderItems(orderId);
    }
    // O5 - Create order

    @Operation(
            summary = "O5 - Create an order",
            description = """
            Creates an order and its items atomically.
            Product prices and total amount are calculated
            by the server. Initial status is PENDING.
            """,
            operationId = "createOrder"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Order created successfully",
                    headers = {
                            @io.swagger.v3.oas.annotations.headers.Header(
                                    name = "Location",
                                    description = "URI of the newly created order",
                                    schema = @io.swagger.v3.oas.annotations.media.Schema(
                                            type = "string",
                                            example = "/api/v1/orders/ORD-1002"
                                    )
                            )
                    }
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid order request",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer or product not found",
                    content = @Content
            )
    })
    @PostMapping
    public Mono<ResponseEntity<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request)
                .map(response ->
                        ResponseEntity.created(
                                URI.create("/api/v1/orders/" + response.orderId())).body(response)
                );
    }

    // O6 - Update order status

    @Operation(
            summary = "O6 - Update order status",
            description = """
            Updates order status using optimistic locking.
            Validates the status transition and expected version.
            Increments version after a successful update.
            """,
            operationId = "updateOrderStatus"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Order status updated successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Stale version or invalid status transition",
                    content = @Content
            )
    })
    @PatchMapping("/{orderId}/status")
    public Mono<OrderResponse> updateOrderStatus(@PathVariable("orderId") String orderId, @Valid @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateOrderStatus(orderId, request);
    }
}
