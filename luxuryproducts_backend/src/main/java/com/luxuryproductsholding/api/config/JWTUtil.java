package com.luxuryproductsholding.api.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;

@Component
public class JWTUtil {
    @Value("${jwt.secret}")
    private String secret;

    public String generateToken(String email, String role) throws IllegalArgumentException, JWTCreationException {

        return JWT.create()
                .withSubject("User Details")
                .withClaim("email", email)
                .withClaim("role", role) //user.getRoles().stream().map(Enum::name).toList()
                .withIssuedAt(new Date())
                .withExpiresAt(this.createExpirationDate())
                .withIssuer("Duck Studios")
                .sign(Algorithm.HMAC256(secret));
    }

    public String generateRefreshToken(String email, String role) throws IllegalArgumentException, JWTCreationException {
        return JWT.create()
                .withSubject("Refresh Token")
                .withClaim("email", email)
                .withClaim("roles", role) //user.getRoles().stream().map(Enum::name).toList()
                .withIssuedAt(new Date())
                .withExpiresAt(this.createRefreshTokenExpirationDate())
                .withIssuer("Duck Studios")
                .sign(Algorithm.HMAC256(secret));
    }


    public String validateTokenAndRetrieveSubject(String token) throws JWTVerificationException {
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(secret))
                .withSubject("User Details")
                .withIssuer("Duck Studios")
                .build();
        DecodedJWT jwt = verifier.verify(token);
        return jwt.getClaim("email").asString();
    }

    private Date createExpirationDate(){
        int expirationHours = 24;
        Calendar appendableDate = Calendar.getInstance();
        appendableDate.setTime(new Date());
        appendableDate.add(Calendar.HOUR, expirationHours);
        return appendableDate.getTime();
    }

    private Date createRefreshTokenExpirationDate() {
        int expirationDays = 30; // Longer expiration time for refresh tokens
        Calendar appendableDate = Calendar.getInstance();
        appendableDate.setTime(new Date());
        appendableDate.add(Calendar.DAY_OF_MONTH, expirationDays);
        return appendableDate.getTime();
    }

    public String extractRole(String token) {
        DecodedJWT jwt = JWT.require(Algorithm.HMAC256(secret))
                .withSubject("User Details")
                .withIssuer("Duck Studios")
                .build()
                .verify(token);

        return jwt.getClaim("role").asString();
    }

    public String extractUserType(String userType) {
        DecodedJWT jwt = JWT.require(Algorithm.HMAC256(secret))
                .withSubject("User Details")
                .withIssuer("Duck Studios")
                .build()
                .verify(userType);

        return jwt.getClaim("userType").asString();
    }
}
