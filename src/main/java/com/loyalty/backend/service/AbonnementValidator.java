package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.model.Abonnement;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Règles de validation métier pour la création/modification d'un abonnement.
 *
 * Répartition des champs par mode :
 * - ACCES_CONTINU        : prix + description uniquement.
 * - BILLET_UNIQUE         : + titre, dateDebut, dateFin, heureDebut, heureFin.
 * - CARNET_CREDITS        : + titre, dateDebut, dateFin, heureDebut, heureFin, nbUtilisationsMax.
 * - HORODATE              : + titre, dateDebut, dateFin, heureDebut, heureFin.
 * - ABONNEMENT            : + titre, dateDebut, dateFin, heureDebut, heureFin,
 *                            avec contrôle de durée exacte (mensuel/trimestriel/...) et anti-chevauchement.
 */
public class AbonnementValidator {

    private static final Set<String> STATUTS_NON_BLOQUANTS = Set.of("EXPIRE", "REFUSE");

    public static void validate(
        AbonnementDTO dto,
        TypeAbonnementDTO type,
        List<Abonnement> abonnementsExistants,
        Integer idEnCoursDeModification,
        String modePartenaire   // ← refAbrev du mode
    ) {
        if (dto.prix() == null || dto.prix() <= 0) {
            throw new IllegalArgumentException("Le prix doit être supérieur à 0.");
        }

        if ("ACCES_CONTINU".equals(modePartenaire)) {
            // Rien de plus à valider : prix + description uniquement.
            return;
        }

        // Tous les autres modes (BILLET_UNIQUE, CARNET_CREDITS, HORODATE, ABONNEMENT)
        // partagent : titre + dates + heures obligatoires.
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
            case "CARNET_CREDITS" -> {
                if (dto.nbUtilisationsMax() == null || dto.nbUtilisationsMax() <= 0) {
                    throw new IllegalArgumentException("Le nombre d'utilisations doit être supérieur à 0.");
                }
            }
            case "ABONNEMENT" -> {
                if (!dto.dateFin().isAfter(dto.dateDebut())) {
                    throw new IllegalArgumentException("La date de fin doit être après la date de début.");
                }
                validerDureeExacte(dto.dateDebut(), dto.dateFin(), type);
                verifierChevauchement(dto, type, abonnementsExistants, idEnCoursDeModification);
            }
            case "BILLET_UNIQUE", "HORODATE" -> {
                // Événement ponctuel (film, concert, créneau parking...) :
                // dateDebut == dateFin est autorisé (même journée), pas de contrôle de durée exacte.
            }
            default -> throw new IllegalArgumentException("Mode partenaire inconnu : " + modePartenaire);
        }
    }

    /**
     * Vérifie que la date de fin correspond exactement à la durée prévue selon le type d'abonnement.
     * Ne s'applique qu'au mode ABONNEMENT (durée fixe au sens du cahier des charges).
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
     * N'est appelée que pour le mode ABONNEMENT (les autres modes datés sont des
     * événements ponctuels indépendants : deux films peuvent avoir lieu le même jour).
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
            if (idEnCoursDeModification != null
                    && idEnCoursDeModification.equals(existant.getIdAbonnement())) {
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