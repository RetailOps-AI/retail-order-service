package com.retailops.retail_order_service.entities;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("order_items")
public class OrderItem {

    @Id
    private String orderItemId;

    private String orderId;

    private String productId;

    private Integer quantity;

    private BigDecimal unitPrice;
}
