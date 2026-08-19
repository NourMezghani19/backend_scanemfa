package com.loyalty.backend.dto;

public record TypeAbonnementCreateRequest(
    String nom,
    Integer idPartenaire ,
    Integer dureeJours ,
    Integer nbfois
) {}