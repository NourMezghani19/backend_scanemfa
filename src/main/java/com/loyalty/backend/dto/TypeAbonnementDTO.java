package com.loyalty.backend.dto;

public record TypeAbonnementDTO(
    Integer idTypeAbonnement,
    PartenaireDTO partenaire,
    String nom,
    Integer dureeJours,
    Integer nbfois,
    Long nombreAbonnements
) {}