package com.luxuryproductsholding.api.dto;

import java.time.LocalDateTime;

public class GiftcardDTO {
    private Long id;
    private Double value;
    private LocalDateTime expiryDate;
    private boolean active;

    private Long productId;
    private String productName;

    public GiftcardDTO() {}

    public GiftcardDTO(Long id, Double value, LocalDateTime expiryDate, boolean active, Long productId, String productName) {
        this.id = id;
        this.value = value;
        this.expiryDate = expiryDate;
        this.active = active;
        this.productId = productId;
        this.productName = productName;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Double getValue() { return value; }

    public void setValue(Double value) { this.value = value; }

    public LocalDateTime getExpiryDate() { return expiryDate; }

    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }

    public boolean isActive() { return active; }

    public void setActive(boolean active) { this.active = active; }

    public Long getProductId() { return productId; }

    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }

    public void setProductName(String productName) { this.productName = productName; }
}
