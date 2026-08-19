package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.model.TypeAbonnement;

public class TypeAbonnementMapper {

    /**
     * Surcharge sans le compteur, pour les cas où le type est simplement imbriqué
     * dans un autre DTO (ex: AbonnementDTO) et où le nombre d'abonnements liés
     * n'a pas de sens à afficher. nombreAbonnements vaut alors 0 par défaut.
     */
    public static TypeAbonnementDTO toDTO(TypeAbonnement t) {
        return toDTO(t, 0L);
    }

    public static TypeAbonnementDTO toDTO(TypeAbonnement t, long nombreAbonnements) {
        return new TypeAbonnementDTO(
            t.getIdTypeAbonnement(),
            PartenaireMapper.toDTO(t.getPartenaire()),
            t.getNom(),
            t.getDureeJours(),
            t.getNbfois(),
            nombreAbonnements
        );
    }
}