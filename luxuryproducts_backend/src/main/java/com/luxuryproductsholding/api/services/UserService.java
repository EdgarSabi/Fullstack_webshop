package com.luxuryproductsholding.api.services;

import com.luxuryproductsholding.api.dao.UserRepository;
import com.luxuryproductsholding.api.models.CustomUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        CustomUser customUser = userRepository.findByEmail(email);
        if (customUser == null) {
            throw new UsernameNotFoundException("User not found with email: " + email);
        }

        String role = customUser.isAdmin() ? "ROLE_ADMIN" : "ROLE_USER";
        System.out.println("Gevonden gebruiker: " + email);
        System.out.println("Is admin? " + customUser.isAdmin());
        System.out.println("Toegekende rol: " + role);

        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role));
        System.out.println("Authorities: " + authorities);

        return new User(email, customUser.getPassword(), authorities);
    }



}