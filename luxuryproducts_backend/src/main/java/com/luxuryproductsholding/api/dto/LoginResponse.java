package com.luxuryproductsholding.api.dto;

public class LoginResponse {
    public String email;
    public String token;
    public String role;
    public String refreshToken;

    public LoginResponse(String email, String token, String role, String refreshToken) {
        this.email = email;
        this.token = token;
        this.role = role;
        this.refreshToken = refreshToken;
    }
}
