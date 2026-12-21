package com.retailops.retail_order_service.security;

import lombok.RequiredArgsConstructor;

import org.springframework.r2dbc.core.DatabaseClient;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.security.web.server.authorization.AuthorizationContext;

import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class OrderAuthorizationService {

    private final DatabaseClient databaseClient;

    public Mono<AuthorizationResult> authorizeCustomer(Mono<Authentication> authentication, AuthorizationContext context) {

        String requestedCustomerId = (String) context.getVariables().get("customerId");

        return authentication
                .filter(JwtAuthenticationToken.class::isInstance)
                .cast(JwtAuthenticationToken.class)
                .filter(JwtAuthenticationToken::isAuthenticated)
                .map(auth -> {
                    String role = auth.getToken().getClaimAsString("role");
                    String authenticatedCustomerId = auth.getToken().getClaimAsString("customerId");
                    return switch (role) {
                        case "ADMIN", "SUPPORT", "SYSTEM" -> true;
                        case "CUSTOMER" -> requestedCustomerId != null && requestedCustomerId.equals(authenticatedCustomerId);
                        default -> false;
                    };
                })
                .<AuthorizationResult>map(AuthorizationDecision::new)
                .defaultIfEmpty(new AuthorizationDecision(false));
    }


    public Mono<AuthorizationResult> authorizeOrder(
            Mono<Authentication> authentication,
            AuthorizationContext context) {
        String orderId = (String) context.getVariables().get("orderId");
        return authentication
                .filter(JwtAuthenticationToken.class::isInstance)
                .cast(JwtAuthenticationToken.class)
                .filter(JwtAuthenticationToken::isAuthenticated)
                .flatMap(auth -> {
                    String role = auth.getToken().getClaimAsString("role");
                    String customerId = auth.getToken().getClaimAsString("customerId");
                    return switch (role) {
                        case "ADMIN", "SUPPORT", "FULFILLMENT", "SYSTEM" -> Mono.just(true);
                        case "CUSTOMER" -> verifyOwnership(orderId, customerId);
                        default ->
                                Mono.just(false);
                    };
                })
                .<AuthorizationResult>map(AuthorizationDecision::new)
                .defaultIfEmpty(new AuthorizationDecision(false));
    }


    private Mono<Boolean> verifyOwnership(String orderId, String customerId) {
        if (orderId == null || customerId == null) {
            return Mono.just(false);
        }
        return databaseClient.sql("""
                SELECT EXISTS (
                    SELECT 1
                    FROM orders
                    WHERE order_id = :orderId
                      AND customer_id = :customerId
                ) AS is_owner
                """)
                .bind("orderId", orderId)
                .bind("customerId", customerId)
                .map((row, metadata) ->
                        Boolean.TRUE.equals(
                                row.get("is_owner", Boolean.class)
                        )
                )
                .one()
                .defaultIfEmpty(false);
    }
}