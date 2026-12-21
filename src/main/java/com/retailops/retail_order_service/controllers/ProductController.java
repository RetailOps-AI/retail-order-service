package com.retailops.retail_order_service.controllers;

import com.retailops.retail_order_service.dtos.responses.ProductResponse;
import com.retailops.retail_order_service.services.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(
        name = "Products",
        description = "Product catalog APIs"
)
public class ProductController {

    private final ProductService productService;

    @Operation(
            summary = "O8 - Retrieve all products",
            description = "Returns all available products"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Products retrieved successfully"
    )
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Flux<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }
}