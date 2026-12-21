package com.retailops.retail_order_service.services;

import com.retailops.retail_order_service.dtos.responses.ProductResponse;
import com.retailops.retail_order_service.repositories.ProductRepository;
import com.retailops.retail_order_service.mappers.ProductMapper;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;


    public Flux<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .map(productMapper::toResponse);
    }
}