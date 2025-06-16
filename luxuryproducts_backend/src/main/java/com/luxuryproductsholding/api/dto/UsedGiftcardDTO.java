package com.luxuryproductsholding.api.dto;

public class UsedGiftcardDTO {
    public String giftcardCode;
    public Double amountUsed;

    public UsedGiftcardDTO() {}

    public UsedGiftcardDTO(String giftcardCode, Double amountUsed) {
        this.giftcardCode = giftcardCode;
        this.amountUsed = amountUsed;
    }
}