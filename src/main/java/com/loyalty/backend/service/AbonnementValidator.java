package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.TypeAbonnement;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Règles de validation métier pour la création/modification d'un abonnement
 * (les entrées catalogue du partenaire — pas les inscriptions individuelles).
 */
public class AbonnementValidator {

    // Statuts qui ne bloquent PAS la création d'un nouvel abonnement sur la
    // même période : un abonnement expiré ou refusé "libère" la période.
    private static final Set<String> STATUTS_NON_BLOQUANTS = Set.of("EXPIRE", "REFUSE");

    public static void validate(
            AbonnementDTO dto,
            TypeAbonnement type,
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

        verifierChevauchement(dto, abonnementsExistants, idEnCoursDeModification);
    }

    /**
     * Empêche deux abonnements du même partenaire (tous types confondus) de
     * se chevaucher sur leurs dates, tant que l'un des deux n'est pas
     * EXPIRE/REFUSE. Exemple : un abonnement du 22/02 au 22/03 empêche tout
     * nouvel abonnement dont l'intervalle croise cette période ; un nouvel
     * abonnement peut démarrer à partir du 22/03 (inclus) sans problème.
     */
    private static void verifierChevauchement(
            AbonnementDTO dto,
            List<Abonnement> abonnementsExistants,
            Integer idEnCoursDeModification
    ) {
        LocalDate nouveauDebut = dto.dateDebut();
        LocalDate nouveauFin = dto.dateFin();

        for (Abonnement existant : abonnementsExistants) {
            // On ignore l'abonnement qu'on est en train de modifier lui-même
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

            LocalDate existantDebut = existant.getDateDebut();
            LocalDate existantFin = existant.getDateFin();

            // Chevauchement strict : le nouveau peut commencer exactement
            // le jour où l'ancien se termine (pas de conflit ce jour-là).
            boolean chevauche = nouveauDebut.isBefore(existantFin)
                    && nouveauFin.isAfter(existantDebut);

            if (chevauche) {
                throw new IllegalStateException(
                        "Cette période chevauche un abonnement existant (" + existantDebut
                        + " → " + existantFin + ", statut " + statutExistant
                        + "). Attendez son expiration ou choisissez des dates qui ne se chevauchent pas."
                );
            }
        }
    }
}