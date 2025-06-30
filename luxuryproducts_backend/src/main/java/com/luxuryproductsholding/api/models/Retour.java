package com.luxuryproductsholding.api.models;

import jakarta.persistence.*;

@Entity
public class Retour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;
    private String name;
    private String email;
    private String description;
    private String dateofRetour;
    private String dateofArrival;

    // Constructors
    public Retour() {
    }

    public Retour(Long orderId, String name, String email, String description, String dateofRetour, String dateofArrival) {
        this.orderId = orderId;
        this.name = name;
        this.email = email;
        this.description = description;
        this.dateofRetour = dateofRetour;
        this.dateofArrival = dateofArrival;
    }

    // Getters and Setters
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDateofRetour() {
        return dateofRetour;
    }

    public void setDateofRetour(String dateofRetour) {
        this.dateofRetour = dateofRetour;
    }

    public String getDateofArrival() {
        return dateofArrival;
    }

    public void setDateofArrival(String dateofArrival) {
        this.dateofArrival = dateofArrival;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}

