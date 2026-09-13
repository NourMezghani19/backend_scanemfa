package com.loyalty.backend.exception;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;


public final class PartenaireValidator {

    private static final Pattern EMAIL_REGEX =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[a-zA-Z]{2,}$");

    private static final Pattern PASSWORD_REGEX = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );

    private static final Map<String, int[]> PHONE_LENGTHS = new HashMap<>();
    static {
        PHONE_LENGTHS.put("+216", new int[]{8, 8});   // Tunisie
        PHONE_LENGTHS.put("+33",  new int[]{9, 9});   // France
        PHONE_LENGTHS.put("+212", new int[]{9, 9});   // Maroc
        PHONE_LENGTHS.put("+213", new int[]{9, 9});   // Algérie
        PHONE_LENGTHS.put("+1",   new int[]{10, 10}); // USA/Canada
        PHONE_LENGTHS.put("+44",  new int[]{10, 10}); // UK
        PHONE_LENGTHS.put("+49",  new int[]{10, 11}); // Allemagne
        PHONE_LENGTHS.put("+39",  new int[]{9, 10});  // Italie
        PHONE_LENGTHS.put("+34",  new int[]{9, 9});   // Espagne
        PHONE_LENGTHS.put("+971", new int[]{9, 9});   // Émirats
        PHONE_LENGTHS.put("+966", new int[]{9, 9});   // Arabie Saoudite
        PHONE_LENGTHS.put("+20",  new int[]{10, 10}); // Égypte
        PHONE_LENGTHS.put("+90",  new int[]{10, 10}); // Turquie
        PHONE_LENGTHS.put("+32",  new int[]{8, 9});   // Belgique
        PHONE_LENGTHS.put("+41",  new int[]{9, 9});   // Suisse
    }

    private PartenaireValidator() {
    }

    public static void validateProfil(String nomEtablissement,
                                       Integer idSecteurActivite,
                                       String adresse,
                                       String emailContact,
                                       String numTelephoneComplet) {
        Map<String, String> errors = new HashMap<>();

        if (isBlank(nomEtablissement)) {
            errors.put("nomEtablissement", "Le nom de l'entreprise est obligatoire.");
        }
        if (idSecteurActivite == null) {
            errors.put("secteurActivite", "Le domaine est obligatoire.");
        }
        if (isBlank(adresse)) {
            errors.put("adresse", "L'adresse est obligatoire.");
        }

        if (isBlank(emailContact)) {
            errors.put("emailContact", "L'email est obligatoire.");
        } else if (!EMAIL_REGEX.matcher(emailContact).matches()) {
            errors.put("emailContact", "Email invalide (ex: nom@domaine.com).");
        }

        String phoneError = validatePhone(numTelephoneComplet);
        if (phoneError != null) {
            errors.put("numTelephone", phoneError);
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }
    }

  
    public static void validateMotDePasse(String ancienMotDePasse,
                                           String nouveauMotDePasse,
                                           String confirmationMotDePasse) {
        Map<String, String> errors = new HashMap<>();

        if (isBlank(ancienMotDePasse)) {
            errors.put("ancienMotDePasse", "L'ancien mot de passe est obligatoire.");
        }

        if (isBlank(nouveauMotDePasse)) {
            errors.put("nouveauMotDePasse", "Le nouveau mot de passe est obligatoire.");
        } else if (!PASSWORD_REGEX.matcher(nouveauMotDePasse).matches()) {
            errors.put("nouveauMotDePasse",
                    "8 caractères min., avec 1 majuscule, 1 minuscule, 1 chiffre et 1 caractère spécial (@$!%*?&).");
        }

        if (confirmationMotDePasse != null) {
            if (isBlank(confirmationMotDePasse)) {
                errors.put("confirmationMotDePasse", "La confirmation est obligatoire.");
            } else if (!confirmationMotDePasse.equals(nouveauMotDePasse)) {
                errors.put("confirmationMotDePasse", "Les mots de passe ne correspondent pas.");
            }
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }
    }

    private static String validatePhone(String numTelephoneComplet) {
        if (isBlank(numTelephoneComplet)) {
            return "Le numéro de téléphone est obligatoire.";
        }

        String indicatif = null;
        for (String code : PHONE_LENGTHS.keySet()) {
            if (numTelephoneComplet.startsWith(code)) {
                if (indicatif == null || code.length() > indicatif.length()) {
                    indicatif = code; 
                }
            }
        }
        if (indicatif == null) {
            indicatif = "+216";
        }

        String numero = numTelephoneComplet.startsWith(indicatif)
                ? numTelephoneComplet.substring(indicatif.length())
                : numTelephoneComplet;

        if (!numero.matches("\\d+")) {
            return "Le numéro ne doit contenir que des chiffres.";
        }

        int[] rule = PHONE_LENGTHS.get(indicatif);
        if (rule == null) {
            return null;
        }

        int len = numero.length();
        int min = rule[0];
        int max = rule[1];
        if (min == max && len != min) {
            return "Le numéro doit contenir exactement " + min + " chiffres.";
        }
        if (len < min || len > max) {
            return "Le numéro doit contenir entre " + min + " et " + max + " chiffres.";
        }
        return null;
    }
    public static String normalizePhoneNumber(String phone) {
    if (phone == null) {
        return null;
    }
    // Supprimer tous les espaces, tirets et caractères non numériques (sauf le + au début)
    String cleaned = phone.replaceAll("[\\s\\-\\(\\)]", "");

    // Si le numéro commence par +216, on retire les 4 premiers caractères
    if (cleaned.startsWith("+216")) {
        return cleaned.substring(4);
    }
    // Si le numéro commence par 216 (sans le +) et fait 11 chiffres
    if (cleaned.startsWith("216") && cleaned.length() == 11) {
        return cleaned.substring(3);
    }
    
    return cleaned;
}

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}