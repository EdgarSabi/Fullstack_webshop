package com.luxuryproductsholding.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public class OrderItemDTO {
    public long orderItemId;
    public Integer quantity;
    public Double subtotal;

    @JsonAlias("variant_id")
    public long variantId;

    @JsonAlias("order_id")
    public long orderId;

    public OrderItemDTO( long orderItemId, Integer quantity, Double subtotal, long variantId, long orderId) {
        this.orderItemId = orderItemId;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.variantId = variantId;
        this.orderId = orderId;
    }
}
