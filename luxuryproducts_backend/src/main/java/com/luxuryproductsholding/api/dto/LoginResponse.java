package com.luxuryproductsholding.api.dto;

public class LoginResponse {
    public String email;
    public String token;

    public String refreshToken;

    public LoginResponse(String email, String token, String refreshToken) {
        this.email = email;
        this.token = token;
        this.refreshToken = refreshToken;
    }
}
