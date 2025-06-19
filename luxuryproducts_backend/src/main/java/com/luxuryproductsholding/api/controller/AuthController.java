package com.luxuryproductsholding.api.controller;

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

        String role = authenticationDTO.isAdmin() ? "ROLE_ADMIN" : "ROLE_USER";

//        CustomUser registerdCustomUser = new CustomUser(
//                authenticationDTO.firstName,
//                authenticationDTO.infix,
//                authenticationDTO.lastName,
//                authenticationDTO.address,
//                authenticationDTO.houseNumber,
//                authenticationDTO.postcode,
//                authenticationDTO.dateOfBirth,
//                authenticationDTO.phoneNumber,
//                authenticationDTO.isAdmin,
//                authenticationDTO.email,
//                encodedPassword
//                );

        CustomUser registerdCustomUser = new CustomUser(
                authenticationDTO.email,
                encodedPassword,
                authenticationDTO.isAdmin()
        );


        String token = jwtUtil.generateToken(registerdCustomUser.getEmail(), registerdCustomUser.getUserType());
        userDAO.save(registerdCustomUser);

        LoginResponse loginResponse = new LoginResponse(registerdCustomUser.getEmail(), token, registerdCustomUser.getUserType());
        return ResponseEntity.ok(loginResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody AuthenticationDTO body) {
        try {
            UsernamePasswordAuthenticationToken authInputToken =
                    new UsernamePasswordAuthenticationToken(body.email, body.password);

            authManager.authenticate(authInputToken);
            CustomUser customUser = userDAO.findByEmail(body.getEmail());

            String role = customUser.getUserType();
            String token = jwtUtil.generateToken(body.email, role);

            LoginResponse loginResponse = new LoginResponse(customUser.getEmail(), token, role);

            return ResponseEntity.ok(loginResponse);

        } catch (AuthenticationException authExc) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "No valid credentials"
            );
        }
    }

}
