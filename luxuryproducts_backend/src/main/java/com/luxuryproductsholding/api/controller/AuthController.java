package com.luxuryproductsholding.api.controller;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.luxuryproductsholding.api.config.JWTUtil;
import com.luxuryproductsholding.api.dao.UserRepository;
import com.luxuryproductsholding.api.dto.AuthenticationDTO;
import com.luxuryproductsholding.api.dto.LoginResponse;
import com.luxuryproductsholding.api.models.CustomUser;
import com.luxuryproductsholding.api.services.CredentialValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userDAO;
    private final JWTUtil jwtUtil;
    private final AuthenticationManager authManager;
    private final PasswordEncoder passwordEncoder;
    private CredentialValidator validator;

    public AuthController(UserRepository userDAO, JWTUtil jwtUtil, AuthenticationManager authManager,
                          PasswordEncoder passwordEncoder, CredentialValidator validator) {
        this.userDAO = userDAO;
        this.jwtUtil = jwtUtil;
        this.authManager = authManager;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@RequestBody AuthenticationDTO authenticationDTO) {
        if (!validator.isValidEmail(authenticationDTO.email)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No valid email provided"
            );
        }

        if (!validator.isValidPassword(authenticationDTO.password)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "No valid password provided"
            );
        }

        CustomUser customUser = userDAO.findByEmail(authenticationDTO.email);

        if (customUser != null){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Can not register with this email"
            );
        }
        String encodedPassword = passwordEncoder.encode(authenticationDTO.password);

        // Ensure userType is either ROLE_ADMIN or ROLE_USER
        String userType = authenticationDTO.userType;
        if (userType == null || (!userType.equals("ROLE_ADMIN") && !userType.equals("ROLE_USER"))) {
            userType = "ROLE_USER"; // Default to ROLE_USER if not specified or invalid
        }

        // Debug output
        System.out.println("Registering user with email: " + authenticationDTO.email);
        System.out.println("User role: " + userType);

        CustomUser registerdCustomUser = new CustomUser(
                authenticationDTO.firstName,
                authenticationDTO.infix,
                authenticationDTO.lastName,
                authenticationDTO.address,
                authenticationDTO.houseNumber,
                authenticationDTO.postcode,
                authenticationDTO.dateOfBirth,
                authenticationDTO.phoneNumber,
                userType,
                authenticationDTO.email,
                encodedPassword
                );

//        CustomUser registerdCustomUser = new CustomUser(
//                authenticationDTO.email,
//                encodedPassword,
//                authenticationDTO.isAdmin()
//        );


        userDAO.save(registerdCustomUser);

        String role = registerdCustomUser.getUserType();

        // Debug output
        System.out.println("Generating token for user: " + registerdCustomUser.getEmail());
        System.out.println("With role: " + role);

        String token = jwtUtil.generateToken(registerdCustomUser.getEmail(), role);
        String refreshToken = jwtUtil.generateRefreshToken(registerdCustomUser.getEmail(), role);

        LoginResponse loginResponse = new LoginResponse(registerdCustomUser.getEmail(), token, role, refreshToken);

        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody AuthenticationDTO body) {
        try {
            UsernamePasswordAuthenticationToken authInputToken =
                    new UsernamePasswordAuthenticationToken(body.email, body.password);

            authManager.authenticate(authInputToken);

            CustomUser customUser = userDAO.findByEmail(body.email);
            String role = customUser.getUserType();

            // Debug output
            System.out.println("User email: " + customUser.getEmail());
            System.out.println("User role: " + role);

            String token = jwtUtil.generateToken(body.email, role);
            String refreshToken = jwtUtil.generateRefreshToken(body.email, role);

            LoginResponse loginResponse = new LoginResponse(customUser.getEmail(), token, role, refreshToken);

            return ResponseEntity.ok(loginResponse);

        } catch (AuthenticationException authExc) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "No valid credentials"
            );
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponse> refreshAccessToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        if (refreshToken != null && !refreshToken.isBlank()) {
            try {
                String email = jwtUtil.validateTokenAndRetrieveSubject(refreshToken);
                String role = jwtUtil.extractUserType(refreshToken);

                // Debug output
                System.out.println("Refreshing token for user: " + email);
                System.out.println("With role: " + role);

                String newAccessToken = jwtUtil.generateToken(email, role);
                String newRefreshToken = jwtUtil.generateRefreshToken(email, role);
                LoginResponse response = new LoginResponse(email, newAccessToken, role, newRefreshToken);
                return ResponseEntity.ok(response);
            } catch (JWTVerificationException e) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
            }
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Refresh token is missing or invalid");
        }
    }
}
