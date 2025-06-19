package com.luxuryproductsholding.api.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Giftcard {
    @Id
    @GeneratedValue
    private Long id;

    private String code;

    private Double originalAmount;

    private Double currentBalance;

    private LocalDateTime expiryDate;

    @ManyToOne(cascade = CascadeType.MERGE)
    @JsonBackReference
    private Product product;

    private boolean active;

    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "owner_id")
    @JsonBackReference
    private CustomUser owner;

    @ManyToOne
    @JoinColumn(name = "card_user_id")
    @JsonBackReference
    private CustomUser cardUser;

    @ManyToOne
    @JoinColumn(name = "order_item_id")
    @JsonBackReference
    private OrderItem orderItem;

    public Giftcard() {}

    public Giftcard(String code, Double originalAmount, Double currentBalance, LocalDateTime expiryDate, Product product, boolean active) {
        this.code = code;
        this.originalAmount = originalAmount;
        this.currentBalance = currentBalance;
        this.expiryDate = expiryDate;
        this.product = product;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Double getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(Double originalAmount) {
        this.originalAmount = originalAmount;
    }

    public Double getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(Double currentBalance) {
        this.currentBalance = currentBalance;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public CustomUser getOwner() {
        return owner;
    }

    public void setOwner(CustomUser owner) {
        this.owner = owner;
    }

    public CustomUser getCardUser() {
        return cardUser;
    }

    public void setCardUser(CustomUser user) {
        this.cardUser = user;
    }

    public OrderItem getOrderItem() {
        return orderItem;
    }

    public void setOrderItem(OrderItem orderItem) {
        this.orderItem = orderItem;
    }
}
