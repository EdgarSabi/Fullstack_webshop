package com.luxuryproductsholding.api.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue
//    @Column(name = "product_id")
    private Long productId;

    private String name;
    private String manufacturer_code;
    private Double price;
    private String description;
    private String brand;
    private String warranty;
    private Integer amount;


//    @ManyToOne(cascade = CascadeType.MERGE)
//    @JsonBackReference
//    private ProductCategory productCategory;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductSpecifications> productSpecifications;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Giftcard> giftcards;

    @OneToMany( mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Variant> variants;

    private boolean isGiftcard;

//    @OneToMany(mappedBy = "product")
//    @JsonManagedReference
//    private List<OrderItem> orderItems;

    @OneToMany(mappedBy= "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ImageUrl> imageUrls;



    public Product() {}

    public Product(String name, String manufacturer_code, Double price, String description, String brand,
                   String warranty, Integer amount//, ProductCategory productCategory
            , boolean isGiftcard) {
        this.name = name;
        this.manufacturer_code = manufacturer_code;
        this.price = price;
        this.description = description;
        this.brand = brand;
        this.warranty = warranty;
        this.amount = amount;
//        this.productCategory = productCategory;
        this.isGiftcard = isGiftcard;
    }



//    public ProductCategory getProductCategory() {
//        return productCategory;
//    }
//
//    public void setProductCategory(ProductCategory productCategory) {
//        this.productCategory = productCategory;
//    }


    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getManufacturer_code() {
        return manufacturer_code;
    }

    public void setManufacturer_code(String manufacturer_code) {
        this.manufacturer_code = manufacturer_code;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getWarranty() {
        return warranty;
    }

    public void setWarranty(String warranty) {
        this.warranty = warranty;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public List<ImageUrl> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<ImageUrl> imageUrls) {
        this.imageUrls = imageUrls;
    }

    public boolean isGiftcard() {
        return isGiftcard;
    }

    public void setGiftcard(boolean giftcard) {
        isGiftcard = giftcard;
    }

    public List<Giftcard> getGiftcards() {
        return giftcards;
    }

    public void setGiftcards(List<Giftcard> giftcards) {
        this.giftcards = giftcards;
    }

    public List<ProductSpecifications> getProductSpecifications() {
        return productSpecifications;
    }

    public void setProductSpecifications(List<ProductSpecifications> productSpecifications) {
        this.productSpecifications = productSpecifications;
    }
}
