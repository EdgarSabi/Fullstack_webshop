package com.luxuryproductsholding.api.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;

@Entity
@Table(name = "variant")
public class Variant {
    @Id
    @GeneratedValue
    private Long variantId;

    private String sku;
    private double price;
    private String currency;
    private Long stock;

    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "product_type_id")
    @JsonBackReference
    private Product product;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb") //attributes_json
//    private Map<String, String[]> attributes;
    private Map<String, List<String>> attributes;



    public Variant() {}

    public Variant(String sku, double price, String currency, Long stock, Product product, Map<String, List<String>> attributes) {
        this.sku = sku;
        this.price = price;
        this.currency = currency;
        this.stock = stock;
        this.product = product;
        this.attributes = attributes;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Long getStock() {
        return stock;
    }

    public void setStock(Long stock) {
        this.stock = stock;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

//    public Map<String, String[]> getAttributes() {
//        return attributes;
//    }
//
//    public void setAttributes(Map<String, String[]> attributes) {
//        this.attributes = attributes;
//    }

    public Map<String, List<String>> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, List<String>> attributes) {
        this.attributes = attributes;
    }
}
