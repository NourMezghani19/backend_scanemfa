package com.loyalty.backend.service;

import com.loyalty.backend.exception.FieldValidationException;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class LoginValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public static void validate(String email, String motDePasse) {
        Map<String, String> errors = new HashMap<>();

        if (email == null || email.isBlank()) {
            errors.put("email", "L'adresse email est obligatoire.");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.put("email", "Veuillez saisir une adresse email valide (ex: test@gmail.com).");
        }

        if (motDePasse == null || motDePasse.isBlank()) {
            errors.put("motDePasse", "Le mot de passe est obligatoire.");
        } else if (motDePasse.length() < 8) {
            errors.put("motDePasse", "Le mot de passe doit contenir au moins 8 caractères.");
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }
    }
}