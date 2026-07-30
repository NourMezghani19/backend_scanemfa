package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.InscriptiondetailDTO;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Inscription;

public class InscriptionMapper {

    public static InscriptiondetailDTO toDTO(Inscription i) {
        var abonnement = i.getAbonnement();

        return new InscriptiondetailDTO(
            i.getIdInscription(),
            i.getUtilisateur().getIdUtilisateur(),
            i.getUtilisateur().getNom(),
            i.getUtilisateur().getPrenom(),
            i.getUtilisateur().getEmail(),
            i.getUtilisateur().getTelephone(),
            i.getDateInscription(),
            toStatutAbrev(i.getStatutInscription()),
            abonnement != null ? abonnement.getIdAbonnement() : null,
            abonnement != null && abonnement.getTypeAbonnement() != null
                    ? abonnement.getTypeAbonnement().getNom() : null,
            abonnement != null ? toStatutAbrev(abonnement.getStatutAbonnement()) : null,
            abonnement != null ? abonnement.getDateDebut() : null,
            abonnement != null ? abonnement.getDateFin() : null,
            abonnement != null ? abonnement.getPrix() : null
        );
    }

    private static String toStatutAbrev(CodeReference statut) {
        return statut != null ? statut.getRefAbrev() : null;
    }
}