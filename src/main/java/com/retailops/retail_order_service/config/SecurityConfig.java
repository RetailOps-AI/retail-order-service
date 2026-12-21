package com.retailops.retail_order_service.config;

import com.retailops.retail_order_service.security.OrderAuthorizationService;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;

import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final OrderAuthorizationService authorizationService;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .logout(ServerHttpSecurity.LogoutSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .authorizeExchange(auth -> auth
                        // Swagger and health endpoints
                        .pathMatchers(
                                HttpMethod.GET,
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/webjars/**",
                                "/actuator/health"
                        ).permitAll()
                        // O7 - Customer creation
                        // Temporarily open for local registration
                        .pathMatchers(
                                HttpMethod.POST,
                                "/api/v1/customers"
                        ).permitAll()
                        // O1 - Retrieve order
                        .pathMatchers(
                                HttpMethod.GET,
                                "/api/v1/orders/{orderId}"
                        ).access(
                                authorizationService::authorizeOrder
                        )
                        // O4 - Retrieve order items
                        .pathMatchers(
                                HttpMethod.GET,
                                "/api/v1/orders/{orderId}/items"
                        ).access(
                                authorizationService::authorizeOrder
                        )

                        // O2 - Retrieve customer profile
                        .pathMatchers(
                                HttpMethod.GET,
                                "/api/v1/customers/{customerId}"
                        ).access(
                                authorizationService::authorizeCustomer
                        )

                        // O3 - Retrieve customer orders
                        .pathMatchers(
                                HttpMethod.GET,
                                "/api/v1/customers/{customerId}/orders"
                        ).access(
                                authorizationService::authorizeCustomer
                        )
                        // O5 - Create order
                        .pathMatchers(
                                HttpMethod.POST,
                                "/api/v1/orders"
                        ).hasAnyRole(
                                "ADMIN",
                                "SUPPORT",
                                "SYSTEM"
                        )
                        // O6 - Update order status
                        .pathMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/orders/{orderId}/status"
                        ).hasAnyRole(
                                "FULFILLMENT",
                                "SYSTEM"
                        )
                        // O8 - Retrieve all products
                        .pathMatchers(
                                HttpMethod.GET,
                                "/api/v1/products"
                        ).authenticated()
                        // Deny any endpoint not explicitly configured
                        .anyExchange().denyAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .build();
    }


    @Bean
    public ReactiveJwtAuthenticationConverterAdapter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }
}