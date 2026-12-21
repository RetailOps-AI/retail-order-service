package com.retailops.retail_order_service.mappers;

import com.retailops.retail_order_service.entities.Product;
import com.retailops.retail_order_service.dtos.responses.ProductResponse;

import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getProductId(),
                product.getName(),
                product.getDescription(),
                product.getPrice()
        );
    }
}