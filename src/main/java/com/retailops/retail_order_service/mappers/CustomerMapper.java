package com.retailops.retail_order_service.mappers;

import com.retailops.retail_order_service.entities.Customer;
import com.retailops.retail_order_service.dtos.responses.CustomerResponse;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getCustomerId(), customer.getName(), customer.getEmail());
    }
}
