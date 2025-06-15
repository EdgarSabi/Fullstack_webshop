package com.luxuryproductsholding.api.config;

import com.luxuryproductsholding.api.dao.OrderDAO;
import com.luxuryproductsholding.api.dao.UserRepository;
import com.luxuryproductsholding.api.dto.OrderDTO;
import com.luxuryproductsholding.api.dto.OrderItemDTO;
import com.luxuryproductsholding.api.models.CustomUser;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class AccountInitializer {

    @Bean
    public CommandLineRunner createDefaultAccounts(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            createAccount(
                    userRepository,
                    passwordEncoder,
                    "admin@testemail.com",
                    "Ducks123!",
                    true
            );

            createAccount(
                    userRepository,
                    passwordEncoder,
                    "user@testemail.com",
                    "Ducks123!",
                    false
            );
        };
    }

    private void createAccount(UserRepository userRepository, PasswordEncoder passwordEncoder,
                               String email, String password, boolean isAdmin) {
        CustomUser existingUser = userRepository.findByEmail(email);
        if (existingUser == null) {
            CustomUser user = new CustomUser(
                    email,
                    passwordEncoder.encode(password),
                    isAdmin
            );
            userRepository.save(user);
        }
    }

}
