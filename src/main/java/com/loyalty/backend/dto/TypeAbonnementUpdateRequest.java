package com.loyalty.backend.dto;

public record TypeAbonnementUpdateRequest(
    String nom ,
    Integer dureeJours ,
    Integer nbfois
) {}