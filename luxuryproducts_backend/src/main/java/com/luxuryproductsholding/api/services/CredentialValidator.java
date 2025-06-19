package com.luxuryproductsholding.api.services;

import org.passay.*;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CredentialValidator {
    public boolean isValidPassword(String password) {
        PasswordValidator validator = new PasswordValidator(Arrays.asList(
                new LengthRule(8, 30),
                new CharacterRule(EnglishCharacterData.Digit, 1),
                new CharacterRule(EnglishCharacterData.LowerCase, 1),
                new CharacterRule(EnglishCharacterData.UpperCase, 1),
                new CharacterRule(EnglishCharacterData.Special, 1),
                new WhitespaceRule()));

        RuleResult result = validator.validate(new PasswordData(password));
        return result.isValid();
    }

    public boolean isValidEmail(String email) {
        final Pattern VALID_EMAIL_ADDRESS_REGEX = Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);
        Matcher matcher = VALID_EMAIL_ADDRESS_REGEX.matcher(email);
        return matcher.find();
    }
}
//package com.luxuryproductsholding.api.services;
//
//import org.passay.*;
//import org.springframework.stereotype.Service;
//
//import java.util.Arrays;
//import java.util.regex.Pattern;
//
//@Service
//public class CredentialValidator {
//
//    // Compile regex once
//    private static final Pattern VALID_EMAIL_ADDRESS_REGEX =
//            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);
//
//    private final PasswordValidator passwordValidator = new PasswordValidator(Arrays.asList(
//            new LengthRule(8, 30),
//            new CharacterRule(EnglishCharacterData.Digit, 1),
//            new CharacterRule(EnglishCharacterData.LowerCase, 1),
//            new CharacterRule(EnglishCharacterData.UpperCase, 1),
//            new CharacterRule(EnglishCharacterData.Special, 1),
//            new WhitespaceRule()
//    ));
//
//    public boolean isValidPassword(String password) {
//        RuleResult result = passwordValidator.validate(new PasswordData(password));
//        return result.isValid();
//        // Optional: log or return passwordValidator.getMessages(result)
//    }
//
//    public boolean isValidEmail(String email) {
//        return VALID_EMAIL_ADDRESS_REGEX.matcher(email).matches();
//    }
//}
