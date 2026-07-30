package com.loyalty.backend.dto;

import java.time.LocalDate;

public record DemandeEnAttenteDTO(
        Integer idInscription,
        Integer idPartenaire,
        String nomEtablissement,
        String logo,
        String nomTypeAbonnement,
        LocalDate dateDebut,
        LocalDate dateFin,
        Float prix
) {
}