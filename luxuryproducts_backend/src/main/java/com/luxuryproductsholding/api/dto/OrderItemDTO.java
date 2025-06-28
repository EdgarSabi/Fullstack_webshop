package com.luxuryproductsholding.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public class OrderItemDTO {
    public long orderItemId;
    public Integer quantity;
    public Double subtotal;
    public boolean retour;


    @JsonAlias("product_id")
    public long productId;

    // Added product name field
    public String productName;

    @JsonAlias("variant_id")
    public long variantId;

    @JsonAlias("order_id")
    public long orderId;

    public OrderItemDTO() {}

    public OrderItemDTO(Integer quantity, Double subtotal, long productId, long variantId, long orderId) {
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.productId = productId;
        this.variantId = variantId;
        this.orderId = orderId;
    }

    public OrderItemDTO( long orderItemId, Integer quantity, Double subtotal, long productId, long orderId, boolean retour, long variantId) {
        this.orderItemId = orderItemId;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.productId = productId;
        this.variantId = variantId;
        this.orderId = orderId;
        this.retour = retour;
    }

    public OrderItemDTO( long orderItemId, Integer quantity, Double subtotal, long productId, long orderId, boolean retour) {
        this.orderItemId = orderItemId;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.productId = productId;
        this.orderId = orderId;
        this.retour = retour;
    }

    // New constructor that includes product name
    public OrderItemDTO( long orderItemId, Integer quantity, Double subtotal, long productId, String productName, long orderId, boolean retour) {
        this.orderItemId = orderItemId;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.productId = productId;
        this.productName = productName;
        this.orderId = orderId;
        this.retour = retour;
    }

    // New constructor that includes product name and variant ID
    public OrderItemDTO( long orderItemId, Integer quantity, Double subtotal, long productId, String productName, long orderId, boolean retour, long variantId) {
        this.orderItemId = orderItemId;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.productId = productId;
        this.productName = productName;
        this.variantId = variantId;
        this.orderId = orderId;
        this.retour = retour;
    }
}
