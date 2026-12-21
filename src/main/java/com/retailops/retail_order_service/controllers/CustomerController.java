package com.retailops.retail_order_service.controllers;

import com.retailops.retail_order_service.OrderStatus;
import com.retailops.retail_order_service.dtos.responses.CustomerResponse;
import com.retailops.retail_order_service.dtos.responses.OrderSummaryResponse;
import com.retailops.retail_order_service.services.CustomerService;
import com.retailops.retail_order_service.services.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.retailops.retail_order_service.dtos.requests.CreateCustomerRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(
        name = "Customers",
        description = "Customer creation, profile and order history APIs"
)
public class CustomerController {
    private final CustomerService customerService;
    private final OrderService orderService;

    public CustomerController(
            CustomerService customerService,
            OrderService orderService) {
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @Operation(
            summary = "O7 - Create customer",
            description = "Internal Auth Service operation. Same ID and identical data can be retried.",
            operationId = "createCustomer"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Customer created"),
            @ApiResponse(responseCode = "200", description = "Identical request already applied"),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "401", description = "Invalid internal credential", content = @Content),
            @ApiResponse(responseCode = "409", description = "Customer ID or email conflict", content = @Content)
    })
    @PostMapping
    public Mono<ResponseEntity<CustomerResponse>> createCustomer(
            @Valid @RequestBody CreateCustomerRequest request) {
        return customerService.createCustomer(request)
                .map(result -> {
                    if (result.created()) {
                        URI location = URI.create("/api/v1/customers/"
                                        + result.customer().customerId()
                        );
                        return ResponseEntity
                                .created(location)
                                .body(result.customer());
                    }
                    return ResponseEntity.ok(result.customer());
                });
    }


    @Operation(
            summary = "O2 - Retrieve customer profile",
            description = "Returns customer ID, name and email.",
            operationId = "getCustomerById"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Customer retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found",
                    content = @Content
            )
    })
    @GetMapping("/{id}")
    public Mono<CustomerResponse> getCustomerById(@PathVariable("id") String id) {
        return customerService.getCustomerById(id);
    }

    // O3 - Retrieve customer orders

    @Operation(
            summary = "O3 - Retrieve customer orders",
            description = """
            Returns all orders belonging to a customer.
            Supports optional status filtering.
            Orders are sorted by orderDate DESC
            and orderId ASC.
            """,
            operationId = "getCustomerOrders"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Customer orders retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid order status",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Customer not found",
                    content = @Content
            )
    })
    @GetMapping("/{id}/orders")
    public Flux<OrderSummaryResponse> getCustomerOrders(
            @PathVariable("id") String customerId,
            @RequestParam(
                    name = "status",
                    required = false
            ) OrderStatus status) {
        return orderService.getCustomerOrders(
                customerId,
                status
        );
    }
}
