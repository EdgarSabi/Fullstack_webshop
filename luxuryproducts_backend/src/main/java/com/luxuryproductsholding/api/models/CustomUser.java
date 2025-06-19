package com.luxuryproductsholding.api.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Entity(name= "users")
public class CustomUser {
    @Id
    @GeneratedValue
    private Long userId;
    private String firstName;
    private String infix;
    private String lastName;
    private String address;
    private Integer houseNumber;
    private String postcode;
    private String dateOfBirth;
    private String phoneNumber;
    private String userType;
    private String email;
    private String password;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<Order> orders;

    @OneToMany(mappedBy = "cardUser", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Giftcard> giftcards = new ArrayList<>();

//    private boolean isAdmin;

    public CustomUser() {}

    public CustomUser(String firstName, String infix, String lastName, String address, Integer houseNumber, String postcode,
                      String dateOfBirth, String phoneNumber, String userType//, boolean isAdmin
            , String email, String password
                ) {
        this.firstName = firstName;
        this.infix = infix;
        this.lastName = lastName;
        this.address = address;
        this.houseNumber = houseNumber;
        this.postcode = postcode;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.userType = userType;
//        this.userType = isAdmin ? "ROLE_ADMIN" : "ROLE_USER";
//        this.isAdmin = isAdmin ? "ROLE_ADMIN" : "ROLE_USER";
        this.email = email;
        this.password = password;

    }

    public CustomUser(String email, String password, String userType) {
        this.email = email;
        this.password = password;
//        this.isAdmin = isAdmin;
//        this.userType = isAdmin ? "ROLE_ADMIN" : "ROLE_USER";
        this.userType = userType;
        this.firstName = "Default";
        this.lastName = "User";
        this.infix = "";
        this.address = "Defaultstraat";
        this.houseNumber = 1;
        this.postcode = "1234AB";
        this.dateOfBirth = "2000-01-01";
        this.phoneNumber = "0612345678";
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getInfix() {
        return infix;
    }

    public void setInfix(String infix) {
        this.infix = infix;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getHouseNumber() {
        return houseNumber;
    }

    public void setHouseNumber(Integer houseNumber) {
        this.houseNumber = houseNumber;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    public List<Giftcard> getGiftcards() {
        return giftcards;
    }

    public void setGiftcards(List<Giftcard> giftcards) {
        this.giftcards = giftcards;
    }

    public Collection<GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority(userType));
    }

//    public boolean isAdmin() {
//        return isAdmin;
//    }
//
//    public void setAdmin(boolean admin) {
//        isAdmin = admin;
//    }
}
