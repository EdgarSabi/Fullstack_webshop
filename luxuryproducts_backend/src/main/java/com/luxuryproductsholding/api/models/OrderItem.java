package com.luxuryproductsholding.api.models;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "orderItemId")

public class OrderItem {
    @Id

    private Long orderItemId;
    private Integer quantity;
    private Double subtotal;
    private boolean retour;

    @ManyToOne(cascade = CascadeType.MERGE)
    private Product product;

    @ManyToOne(cascade = CascadeType.MERGE)
    private Variant variant;

    @ManyToOne(cascade = CascadeType.MERGE)
    private Order order;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "order_item_id")
    private List<Giftcard> giftcards = new ArrayList<>();


    public OrderItem() {}

    public OrderItem( long orderItemId,Integer quantity, Double subtotal, Order order, Product product, Variant variant, boolean retour) {
        this.orderItemId = orderItemId;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.order = order;
        this.product = product;
        this.retour = retour;
        this.variant = variant;
    }

    public void setGiftcards(List<Giftcard> giftcards) {
        this.giftcards = giftcards;
    }

    public void addGiftcard(Giftcard giftcard) {
        this.giftcards.add(giftcard);
    }


    public Long getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Variant getVariant() {
        return variant;
    }

    public void setVariant(Variant variant) {
        this.variant = variant;
    }

    public Order getOrder() {
        return this.order;
    }

    public void setOrder(Order userOrder) {
        this.order = userOrder;
    }

    public boolean getRetour() {return retour; }

    public void setRetour(boolean retour) {this.retour = retour; }
}
