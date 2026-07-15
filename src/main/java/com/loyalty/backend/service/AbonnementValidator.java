package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.exception.AbonnementValidationException;
import com.loyalty.backend.model.TypeAbonnement;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AbonnementValidator {

    public static void validate(AbonnementDTO dto, TypeAbonnement type) {
        Map<String, String> errors = new HashMap<>();

        if (dto.prix() == null || dto.prix() <= 0) {
            errors.put("prix", "Le prix doit être supérieur à 0.");
        }

        if (dto.dateDebut() == null) {
            errors.put("dateDebut", "La date de début est obligatoire.");
        }
        if (dto.dateFin() == null) {
            errors.put("dateFin", "La date de fin est obligatoire.");
        }

        if (dto.dateDebut() != null && dto.dateFin() != null) {
            if (!dto.dateFin().isAfter(dto.dateDebut())) {
                errors.put("dateFin", "La date de fin doit être après la date de début.");
            } else {
                Integer dureeMaxMois = getDureeMaxMois(type);
                if (dureeMaxMois != null) {
                    LocalDate maxDateFin = dto.dateDebut().plusMonths(dureeMaxMois);
                    if (dto.dateFin().isAfter(maxDateFin)) {
                        errors.put("dateFin",
                                "Pour ce type, la durée ne peut pas dépasser " + dureeMaxMois + " mois.");
                    }
                }
            }
        }

        if (!errors.isEmpty()) {
            throw new AbonnementValidationException(errors);
        }
    }

    // Ajuste ces mots-clés si tes libellés de type diffèrent
    private static Integer getDureeMaxMois(TypeAbonnement type) {
    if (type == null || type.getNom() == null) return null;
    String nom = type.getNom().toLowerCase(Locale.FRENCH);

    if (nom.contains("mensuel")) return 1;
    if (nom.contains("trimestriel")) return 3;
    if (nom.contains("semestriel")) return 6;
    if (nom.contains("annuel")) return 12;
    return null;
}
}