package com.luxuryproductsholding.api.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.luxuryproductsholding.api.services.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JWTFilter extends OncePerRequestFilter {

    private final UserService userService;
    private final JWTUtil jwtTokenUtil;

    public JWTFilter(UserService userService, JWTUtil jwtTokenUtil) {
        this.userService = userService;
        this.jwtTokenUtil = jwtTokenUtil;
    }

//    @Override
//    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//        String authHeader = request.getHeader("Authorization");
//        if (authHeader != null && !authHeader.isBlank() && authHeader.startsWith("Bearer ")) {
//            System.out.println("JWT Authentication required for: " + request.getServletPath());
//            String jwt = authHeader.substring(7);
//
//            if (jwt == null || jwt.isBlank()) {
//                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid JWT Token in Bearer Header");
//                return;
//            } else {
//                try {
//                    String email = jwtTokenUtil.validateTokenAndRetrieveSubject(jwt);
//
//                    UserDetails userDetails = userService.loadUserByUsername(email);
//
//                    String role = JWT.decode(jwt).getClaim("role").asString();
//                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);
//
//                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
//                            userDetails, null, Collections.singletonList(authority)
//                    );
//                    SecurityContextHolder.getContext().setAuthentication(authToken);
//
//                } catch (JWTVerificationException exc) {
//                    System.out.println("JWT is niet geldig: " + exc.getMessage());
//                    response.sendError(401, "JWT is ongeldig: " + exc.getMessage());
//                    return;
//                }
//            }
//        } else {
//            System.out.println("Geen Authorization header gevonden voor: " + request.getServletPath());
//        }
//
//        filterChain.doFilter(request, response);
//    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && !authHeader.isBlank() && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7);
            if (jwt == null || jwt.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid JWT Token in Bearer Header");
                return;
            } else {
                try {
                    // Attempt to validate the token
                    String email = jwtTokenUtil.validateTokenAndRetrieveSubject(jwt);
                    UserDetails userDetails = userService.loadUserByUsername(email);
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(email, userDetails.getPassword(), userDetails.getAuthorities());
                    if (SecurityContextHolder.getContext().getAuthentication() == null) {
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                } catch (JWTVerificationException exc) {
                    // If the token is expired, attempt to refresh it
                    if (exc.getMessage().contains("The Token has expired")) {
                        // Refresh the token (call your refresh endpoint here or handle this logic within your app)
                        response.sendError(401, "Token expired. Please refresh your token.");
                        return;
                    }
                    response.sendError(401, exc.getMessage());
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}



