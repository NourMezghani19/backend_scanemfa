package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.model.Abonnement;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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

        // 1. Validation de la durée maximale selon le type
        validerDureeMaximales(dto.dateDebut(), dto.dateFin(), type);

        // 2. Vérification du chevauchement (filtré STRICTEMENT par le même type)
        verifierChevauchement(dto, type, abonnementsExistants, idEnCoursDeModification);
    }

    /**
     * Vérifie que la période ne dépasse pas la durée autorisée selon le nom du type.
     */
    private static void validerDureeMaximales(LocalDate dateDebut, LocalDate dateFin, TypeAbonnementDTO type) {
        if (type == null || type.nom() == null) return;

        String nomType = type.nom().toLowerCase();
        long jours = ChronoUnit.DAYS.between(dateDebut, dateFin);

        if (nomType.contains("mensuel") && jours > 31) {
            throw new IllegalArgumentException("Un abonnement de type Mensuel ne peut pas dépasser 1 mois (31 jours).");
        } else if (nomType.contains("trimestriel") && jours > 93) {
            throw new IllegalArgumentException("Un abonnement de type Trimestriel ne peut pas dépasser 3 mois (93 jours).");
        } else if (nomType.contains("semestriel") && jours > 184) {
            throw new IllegalArgumentException("Un abonnement de type Semestriel ne peut pas dépasser 6 mois (184 jours).");
        } else if (nomType.contains("annuel") && jours > 366) {
            throw new IllegalArgumentException("Un abonnement de type Annuel ne peut pas dépasser 1 an (366 jours).");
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