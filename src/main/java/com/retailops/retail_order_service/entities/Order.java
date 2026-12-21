package com.retailops.retail_order_service.entities;

import com.retailops.retail_order_service.OrderStatus;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("orders")
public class Order {

    @Id
    private String orderId;

    private String customerId;

    private OffsetDateTime orderDate;

    private OrderStatus status;

    private BigDecimal totalAmount;

    private String currency;

    @Version
    private Long version;

    private OffsetDateTime updatedAt;
}
