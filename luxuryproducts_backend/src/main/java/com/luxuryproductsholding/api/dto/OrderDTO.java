package com.luxuryproductsholding.api.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;

public class OrderDTO {
    public Long orderId;
    public Double totalPrice;
    public String date;
    public String status;
    public List<OrderItemDTO> orderItems;
    public String appliedGiftcardCode;  // For backward compatibility
    public Double giftcardAmount;       // For backward compatibility
    public List<UsedGiftcardDTO> usedGiftcards;  // New field for multiple giftcards
    public boolean retour;
    @JsonAlias("user_id")
    public long userId;

    public OrderDTO() {}

    public OrderDTO(Double totalPrice, String date, String status, long userId,
                    List<OrderItemDTO> orderItems, String appliedGiftcardCode, Double giftcardAmount) {
        this.totalPrice = totalPrice;
        this.date = date;
        this.status = status;
        this.userId = userId;
        this.orderItems = orderItems;
        this.appliedGiftcardCode = appliedGiftcardCode;
        this.giftcardAmount = giftcardAmount;
    }

    public OrderDTO(Double totalPrice, String date, String status, long userId,
                    List<OrderItemDTO> orderItems, List<UsedGiftcardDTO> usedGiftcards) {
        this.totalPrice = totalPrice;
        this.date = date;
        this.status = status;
        this.userId = userId;
        this.orderItems = orderItems;
        this.usedGiftcards = usedGiftcards;
    }

    public OrderDTO(Long orderId, Double totalPrice, String date, String status, long userId, List<OrderItemDTO> orderItems, boolean retour) {
        this.totalPrice = totalPrice;
        this.date = date;
        this.status = status;
        this.userId = userId;
        this.orderItems = orderItems;
        this.retour = retour;
        this.orderId = orderId;
    }

    public OrderDTO(Long orderId, Double totalPrice, String date, String status, long userId, List<OrderItemDTO> orderItems, boolean retour, List<UsedGiftcardDTO> usedGiftcards) {
        this.totalPrice = totalPrice;
        this.date = date;
        this.status = status;
        this.userId = userId;
        this.orderItems = orderItems;
        this.retour = retour;
        this.orderId = orderId;
        this.usedGiftcards = usedGiftcards;
    }

    // Constructor for backward compatibility with tests
    public OrderDTO(Double totalPrice, String date, String status, long userId, List<OrderItemDTO> orderItems) {
        this.totalPrice = totalPrice;
        this.date = date;
        this.status = status;
        this.userId = userId;
        this.orderItems = orderItems;
    }

}
