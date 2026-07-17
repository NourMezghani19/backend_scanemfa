package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.exception.AbonnementValidationException;
import com.loyalty.backend.exception.AbonnementDoublonExpireException;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.TypeAbonnement;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AbonnementValidator {

    public static void validate(
            AbonnementDTO dto,
            TypeAbonnement type,
            List<Abonnement> abonnementsExistants,
            Integer idAbonnementEnEdition
    ) {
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

        if (type == null || abonnementsExistants == null
                || dto.dateDebut() == null || dto.dateFin() == null || dto.prix() == null) {
            return;
        }

        // Un doublon = même type, MÊME date de début, MÊME date de fin, MÊME prix.
        // Deux abonnements du même type mais avec des dates ou un prix différents
        // sont des offres distinctes et ne se bloquent pas entre elles.
        Abonnement doublonExact = null;

        for (Abonnement existant : abonnementsExistants) {
            boolean estLuiMeme = idAbonnementEnEdition != null
                    && existant.getIdAbonnement().equals(idAbonnementEnEdition);
            if (estLuiMeme) {
                continue;
            }

            boolean memeType = existant.getTypeAbonnement() != null
                    && existant.getTypeAbonnement().getIdTypeAbonnement()
                            .equals(type.getIdTypeAbonnement());
            if (!memeType) {
                continue;
            }

            boolean memeDateDebut = dto.dateDebut().equals(existant.getDateDebut());
            boolean memeDateFin = dto.dateFin().equals(existant.getDateFin());
            boolean memePrix = existant.getPrix() != null
                    && Float.compare(existant.getPrix(), dto.prix()) == 0;

            if (memeDateDebut && memeDateFin && memePrix) {
                doublonExact = existant;
                break; // un seul exemplaire identique suffit à trancher
            }
        }

        if (doublonExact == null) {
            return; // aucune combinaison type+dates+prix identique -> création autorisée
        }

        String statutStocke = doublonExact.getStatutAbonnement() != null
                ? doublonExact.getStatutAbonnement().getRefAbrev()
                : null;
        boolean dateFinDepassee = doublonExact.getDateFin() != null
                && doublonExact.getDateFin().isBefore(LocalDate.now());
        boolean estExpireEffectif = "EXPIRE".equals(statutStocke) || dateFinDepassee;

        if (estExpireEffectif) {
            throw new AbonnementDoublonExpireException(doublonExact.getIdAbonnement());
        } else {
            Map<String, String> doublonError = new HashMap<>();
            doublonError.put("idTypeAbonnement",
                    "Un abonnement identique (même type, mêmes dates, même prix) existe déjà. Modifiez-le plutôt que d'en créer un nouveau.");
            throw new AbonnementValidationException(doublonError);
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