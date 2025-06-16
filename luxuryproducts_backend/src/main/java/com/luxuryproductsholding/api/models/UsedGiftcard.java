package com.luxuryproductsholding.api.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
public class UsedGiftcard {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "giftcard_id")
    private Giftcard giftcard;

    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonBackReference
    private Order order;

    private Double amountUsed;

    public UsedGiftcard() {}

    public UsedGiftcard(Giftcard giftcard, Order order, Double amountUsed) {
        this.giftcard = giftcard;
        this.order = order;
        this.amountUsed = amountUsed;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Giftcard getGiftcard() {
        return giftcard;
    }

    public void setGiftcard(Giftcard giftcard) {
        this.giftcard = giftcard;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Double getAmountUsed() {
        return amountUsed;
    }

    public void setAmountUsed(Double amountUsed) {
        this.amountUsed = amountUsed;
    }
}