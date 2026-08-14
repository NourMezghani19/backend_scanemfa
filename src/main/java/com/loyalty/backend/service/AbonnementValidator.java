package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.model.Abonnement;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Règles de validation métier pour la création/modification d'un abonnement.
 */
public class AbonnementValidator {

    private static final Set<String> STATUTS_NON_BLOQUANTS = Set.of("EXPIRE", "REFUSE");

    public static void validate(
            AbonnementDTO dto,
            TypeAbonnementDTO type,
            List<Abonnement> abonnementsExistants,
            Integer idEnCoursDeModification
    ) {
        if (dto.dateDebut() == null || dto.dateFin() == null) {
            throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires.");
        }
        if (!dto.dateFin().isAfter(dto.dateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début.");
        }
        if (dto.prix() == null || dto.prix() <= 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur à 0.");
        }

        // 1. Validation de la durée exacte selon le type
        validerDureeExacte(dto.dateDebut(), dto.dateFin(), type);

        // 2. Vérification du chevauchement (filtré STRICTEMENT par le même type)
        verifierChevauchement(dto, type, abonnementsExistants, idEnCoursDeModification);
    }

    /**
     * Vérifie que la date de fin correspond exactement à la durée prévue selon le type d'abonnement.
     */
    private static void validerDureeExacte(LocalDate dateDebut, LocalDate dateFin, TypeAbonnementDTO type) {
        if (type == null || type.nom() == null) return;

        String nomType = type.nom().trim().toLowerCase();
        LocalDate dateFinAttendue;

        switch (nomType) {
            case "mensuel":
                dateFinAttendue = dateDebut.plusMonths(1);
                break;
            case "trimestriel":
                dateFinAttendue = dateDebut.plusMonths(3);
                break;
            case "semestriel":
                dateFinAttendue = dateDebut.plusMonths(6);
                break;
            case "annuel":
                dateFinAttendue = dateDebut.plusYears(1);
                break;
            default:
                return; // Type non répertorié ou personnalisé
        }

        if (!dateFin.equals(dateFinAttendue)) {
            String dureeTexte = switch (nomType) {
                case "mensuel" -> "1 mois";
                case "trimestriel" -> "3 mois";
                case "semestriel" -> "6 mois";
                case "annuel" -> "1 an";
                default -> "la durée spécifiée";
            };

            throw new IllegalArgumentException(
                String.format("Pour un abonnement %s, la date de fin doit être exactement de %s après la date de début (soit le %s).",
                    type.nom(), dureeTexte, dateFinAttendue)
            );
        }
    }

    /**
     * Empêche deux abonnements DU MÊME TYPE d'un même partenaire de se chevaucher.
     */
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
            // Ignorer l'abonnement en cours de modification
            if (idEnCoursDeModification != null
                    && idEnCoursDeModification.equals(existant.getIdAbonnement())) {
                continue;
            }

            // Ignorer si le statut est non bloquant (EXPIRE, REFUSE)
            String statutExistant = existant.getStatutAbonnement() != null
                    ? existant.getStatutAbonnement().getRefAbrev()
                    : null;
            if (STATUTS_NON_BLOQUANTS.contains(statutExistant)) {
                continue;
            }

            // Récupération de l'ID du type de l'abonnement existant
            Integer idTypeExistant = existant.getTypeAbonnement() != null 
                    ? existant.getTypeAbonnement().getIdTypeAbonnement() 
                    : null;

            // SI LES TYPES SONT DIFFÉRENTS : On ignore le chevauchement (autorisé)
            if (idTypeExistant != null && idNouveauType != null && !idTypeExistant.equals(idNouveauType)) {
                continue;
            }

            LocalDate existantDebut = existant.getDateDebut();
            LocalDate existantFin = existant.getDateFin();

            // Vérification de la superposition des dates
            boolean chevauche = nouveauDebut.isBefore(existantFin)
                    && nouveauFin.isAfter(existantDebut);

            if (chevauche) {
                String nomTypeDisplay = existant.getTypeAbonnement() != null 
                        ? existant.getTypeAbonnement().getNom() 
                        : "ce type";

                throw new IllegalStateException(
                        "Cette période chevauche un abonnement existant de type « " + nomTypeDisplay + " » (" 
                        + existantDebut + " → " + existantFin + ", statut " + statutExistant
                        + "). Choisissez d'autres dates ou attendez son expiration."
                );
            }
        }
    }
}