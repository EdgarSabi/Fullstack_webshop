package com.luxuryproductsholding.api.dto;

import java.time.LocalDateTime;
import java.util.List;

public class GiftcardProductDTO {
    public String name;
    public String description;
    public Double price;
    public String brand;
    public String warranty;
    public Integer amount;
    public List<ImageUrlDTO> imageUrlDTO;
    
    // Gift card specific fields
    public Double initialBalance;
    public LocalDateTime expiryDate;
    
    public GiftcardProductDTO() {
    }
    
    public GiftcardProductDTO(String name, String description, Double price, String brand,
                      String warranty, Integer amount, List<ImageUrlDTO> imageUrlDTO,
                      Double initialBalance, LocalDateTime expiryDate) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.brand = brand;
        this.warranty = warranty;
        this.amount = amount;
        this.imageUrlDTO = imageUrlDTO;
        this.initialBalance = initialBalance;
        this.expiryDate = expiryDate;
    }
}