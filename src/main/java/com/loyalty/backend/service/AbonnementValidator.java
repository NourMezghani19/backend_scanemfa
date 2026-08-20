package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.model.Abonnement;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class AbonnementValidator {

    private static final Set<String> STATUTS_NON_BLOQUANTS = Set.of("EXPIRE", "REFUSE");

    public static void validate(
        AbonnementDTO dto,
        TypeAbonnementDTO type,
        List<Abonnement> abonnementsExistants,
        Integer idEnCoursDeModification,
        String modePartenaire
    ) {
        if (dto.prix() == null || dto.prix() <= 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur à 0.");
        }

        // Accès continu : ni titre, ni dates, ni heures, ni séances.
        if ("ACCES_CONTINU".equals(modePartenaire)) {
            return;
        }

        // CORRECTION - Carnet/crédits : le nombre de séances doit être renseigné et
        // correspondre exactement au nbfois défini dans le TypeAbonnement (ni plus, ni moins).
        if ("CARNET_CREDITS".equals(modePartenaire)) {
            if (dto.nbUtilisationsMax() == null || dto.nbUtilisationsMax() <= 0) {
                throw new IllegalArgumentException("Le nombre de séances doit être supérieur à 0.");
            }
            if (type != null && type.nbfois() != null && type.nbfois() > 0
                    && !dto.nbUtilisationsMax().equals(type.nbfois())) {
                throw new IllegalArgumentException(
                        String.format("Pour le type « %s », le nombre de séances doit être exactement %d (ni plus, ni moins).",
                                type.nom(), type.nbfois()));
            }
            return;
        }

        if (dto.titre() == null || dto.titre().isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire.");
        }
        if (dto.dateDebut() == null || dto.dateFin() == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires.");
        }
        if (dto.dateFin().isBefore(dto.dateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après ou égale à la date de début.");
        }
        if (dto.heureDebut() == null || dto.heureFin() == null) {
            throw new IllegalArgumentException("Les heures de début et de fin sont obligatoires.");
        }

        switch (modePartenaire) {
            case "ABONNEMENT" -> {
                if (!dto.dateFin().isAfter(dto.dateDebut())) {
                    throw new IllegalArgumentException("La date de fin doit être après la date de début.");
                }
                
                // Vérification dynamique basée sur la durée en jours définie dans le TypeAbonnement
                if (type != null && type.dureeJours() != null && type.dureeJours() > 0) {
                    LocalDate dateFinAttendue = dto.dateDebut().plusDays(type.dureeJours());
                    if (!dto.dateFin().equals(dateFinAttendue)) {
                        throw new IllegalArgumentException(
                            String.format("Pour le type « %s », la date de fin doit être exactement de %d jour(s) après la date de début (soit le %s).",
                                type.nom(), type.dureeJours(), dateFinAttendue)
                        );
                    }
                }

                verifierChevauchement(dto, type, abonnementsExistants, idEnCoursDeModification);
            }
            case "BILLET_UNIQUE", "HORODATE" -> {
                // Pas de contrôle particulier
            }
            default -> throw new IllegalArgumentException("Mode partenaire inconnu : " + modePartenaire);
        }
    }

    private static void verifierChevauchement(
            AbonnementDTO dto,
            TypeAbonnementDTO type,
            List<Abonnement> abonnementsExistants,
            Integer idEnCoursDeModification
    ) {
        LocalDate nouveauDebut = dto.dateDebut();
        LocalDate nouveauFin = dto.dateFin();
        Integer idNouveauType = (type != null) ? type.idTypeAbonnement() : null;

        for (Abonnement existant : abonnementsExistants) {
            if (idEnCoursDeModification != null && idEnCoursDeModification.equals(existant.getIdAbonnement())) {
                continue;
            }

            String statutExistant = existant.getStatutAbonnement() != null
                    ? existant.getStatutAbonnement().getRefAbrev()
                    : null;
            if (STATUTS_NON_BLOQUANTS.contains(statutExistant)) {
                continue;
            }

            Integer idTypeExistant = existant.getTypeAbonnement() != null
                    ? existant.getTypeAbonnement().getIdTypeAbonnement()
                    : null;

            if (idTypeExistant != null && idNouveauType != null && !idTypeExistant.equals(idNouveauType)) {
                continue;
            }

            LocalDate existantDebut = existant.getDateDebut();
            LocalDate existantFin = existant.getDateFin();

            boolean chevauche = nouveauDebut.isBefore(existantFin) && nouveauFin.isAfter(existantDebut);

            if (chevauche) {
                String nomTypeDisplay = existant.getTypeAbonnement() != null
                        ? existant.getTypeAbonnement().getNom()
                        : "ce type";

                throw new IllegalStateException(
                        "Cette période chevauche un abonnement existant de type « " + nomTypeDisplay + " » ("
                        + existantDebut + " → " + existantFin + "). Choisissez d'autres dates."
                );
            }
        }
    }
}