package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.DemandeEnAttenteDTO;
import com.loyalty.backend.dto.InscriptiondetailDTO;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.model.TypeAbonnement;

import java.time.LocalDate;

public class InscriptionMapper {

    public static InscriptiondetailDTO toDTO(Inscription i) {
        Abonnement abonnement = i.getAbonnement();

        return new InscriptiondetailDTO(
            i.getIdInscription(),
            i.getUtilisateur() != null ? i.getUtilisateur().getIdUtilisateur() : null,
            i.getUtilisateur() != null ? i.getUtilisateur().getNom() : null,
            i.getUtilisateur() != null ? i.getUtilisateur().getPrenom() : null,
            i.getUtilisateur() != null ? i.getUtilisateur().getEmail() : null,
            i.getUtilisateur() != null ? i.getUtilisateur().getTelephone() : null,
            i.getDateInscription(),
            extraireCodeAbrev(i.getStatutInscription()),
            abonnement != null ? abonnement.getIdAbonnement() : null,
            extraireNomAbonnement(abonnement),
            extraireStatutAbonnement(abonnement),
            abonnement != null ? abonnement.getDateDebut() : null,
            abonnement != null ? abonnement.getDateFin() : null,
            abonnement != null ? abonnement.getPrix() : null
        );
    }

    // Remplacez getNomPartenaire() par getNom() selon votre classe Partenaire
public static DemandeEnAttenteDTO toDemandeEnAttenteDTO(Inscription i) {
    Abonnement abonnement = i.getAbonnement();

    return new DemandeEnAttenteDTO(
        i.getIdInscription(),
        i.getPartenaire() != null ? i.getPartenaire().getIdPartenaire() : null,
        i.getPartenaire() != null ? i.getPartenaire().getNomEtablissement() : null, // <--- CORRECTION ICI
        abonnement != null ? abonnement.getIdAbonnement() : null,
        extraireNomAbonnement(abonnement),
        extraireStatutAbonnement(abonnement),
        abonnement != null ? abonnement.getDateDebut() : null,
        abonnement != null ? abonnement.getDateFin() : null,
        abonnement != null ? abonnement.getPrix() : null,
        i.getDateInscription()
    );
}

    private static String extraireNomAbonnement(Abonnement abonnement) {
        if (abonnement == null) return null;
        if (abonnement.getTitre() != null && !abonnement.getTitre().isBlank()) {
            return abonnement.getTitre();
        }
        TypeAbonnement type = abonnement.getTypeAbonnement();
        return type != null ? type.getNom() : null;
    }

    private static String extraireStatutAbonnement(Abonnement abonnement) {
        if (abonnement == null || abonnement.getTypeAbonnement() == null) {
            return null;
        }

        // On vérifie le nom ou libellé du type d'abonnement
        TypeAbonnement type = abonnement.getTypeAbonnement();
        String nomType = type.getNom();

        if (nomType == null) {
            return null;
        }

        String nomTypeUpper = nomType.toUpperCase();
        boolean estHorodate = nomTypeUpper.contains("HORODATE");
        boolean estBilletUnique = nomTypeUpper.contains("BILLET") || nomTypeUpper.contains("UNIQUE");

        // Règle métier : Si ce n'est NI Horodaté NI Billet Unique -> retourne null (champ masqué du JSON)
        if (!estHorodate && !estBilletUnique) {
            return null;
        }

        // Pour ces 2 modes, vérification de l'activité
        LocalDate aujourdhui = LocalDate.now();
        boolean estDansLesDates = (abonnement.getDateDebut() == null || !aujourdhui.isBefore(abonnement.getDateDebut()))
                               && (abonnement.getDateFin() == null || !aujourdhui.isAfter(abonnement.getDateFin()));

        String statutAbrev = extraireCodeAbrev(abonnement.getStatutAbonnement());

        if ("ACTIF".equalsIgnoreCase(statutAbrev) && estDansLesDates) {
            return "ACTIF";
        }

        return "INACTIF";
    }

    /**
     * Lit la propriété `refAbrev` de l'entité CodeReference de manière null-safe.
     */
    private static String extraireCodeAbrev(CodeReference codeRef) {
        return codeRef != null ? codeRef.getRefAbrev() : null;
    }
}