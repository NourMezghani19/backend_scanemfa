package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.CodeReference;

public class AbonnementMapper {

    public static AbonnementDTO toDTO(Abonnement a, long nbMembres) {
        return new AbonnementDTO(
            a.getIdAbonnement(),
            PartenaireMapper.toDTO(a.getPartenaire()),
            TypeAbonnementMapper.toDTO(a.getTypeAbonnement()),
            a.getTitre(),
            a.getDateDebut(),
            a.getDateFin(),
            a.getHeureDebut(),
            a.getHeureFin(),
            toStatutDTO(a.getStatutAbonnement()),
            a.getPrix(),
            a.getDescription(),
            a.getNbUtilisationsMax(),
            a.getDureeVisiteJours(),
            nbMembres
        );
    }

    private static CodeReferenceDTO toStatutDTO(CodeReference statut) {
        if (statut == null) return null;
        return new CodeReferenceDTO(
            statut.getIdRef(),
            statut.getRefDomaine(),
            statut.getRefAbrev(),
            statut.getRefValeur()
        );
    }
}