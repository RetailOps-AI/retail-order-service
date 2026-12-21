package com.retailops.retail_order_service.services;

import com.retailops.retail_order_service.dtos.responses.CustomerResponse;
import com.retailops.retail_order_service.dtos.requests.CreateCustomerRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import com.retailops.retail_order_service.repositories.CustomerRepository;
import com.retailops.retail_order_service.mappers.CustomerMapper;
import com.retailops.retail_order_service.exceptions.CustomerNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public Mono<CustomerResponse> getCustomerById(String id) {
        return customerRepository.findById(id)
            .switchIfEmpty(Mono.defer(() -> Mono.error(new CustomerNotFoundException(id))))
            .map(customerMapper::toResponse);
    }

    public record CreationResult(CustomerResponse customer, boolean created) {}

    public Mono<CreationResult> createCustomer(CreateCustomerRequest request) {
        String id = request.customerId();
        String name = request.name().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        return customerRepository.insertCustomer(id, name, email)
                .flatMap(rows -> {
                    if (rows == 1) {
                        return Mono.just(new CreationResult(
                                new CustomerResponse(id, name, email), true));
                    }

                    return customerRepository.findById(id)
                            .map(customerMapper::toResponse)
                            .filter(customer -> name.equals(customer.name())
                                    && email.equals(customer.email()))
                            .map(customer -> new CreationResult(customer, false))
                            .switchIfEmpty(Mono.error(new ResponseStatusException(
                                    HttpStatus.CONFLICT,
                                    "Customer ID or email already exists")));
                });
    }
}
