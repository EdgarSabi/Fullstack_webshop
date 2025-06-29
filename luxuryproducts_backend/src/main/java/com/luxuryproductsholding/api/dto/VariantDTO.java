package com.luxuryproductsholding.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;
import java.util.Map;

public class VariantDTO {

    public Long variantId;
    public String sku;
    public double price;
    public String currency;
    public Long stock;

    @JsonAlias("product_id")
    public Long productId;

    public Map<String, List<String>> attributes;

    public VariantDTO(Long variantId, String sku, double price, String currency, Long stock, Long productId, Map<String, List<String>> attributes){
        this.variantId = variantId;
        this.sku = sku;
        this.price = price;
        this.currency = currency;
        this.stock = stock;
        this.productId = productId;
        this.attributes = attributes;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }
}
