package com.loyalty.backend.dto;

import java.time.LocalDate;

public record AbonnementDTO(
    Integer idAbonnement,
    PartenaireDTO partenaire,
    TypeAbonnementDTO typeAbonnement,
    LocalDate dateDebut,
    LocalDate dateFin,
    CodeReferenceDTO statutAbonnement,
    Float prix,
    String description,
    Long dureeVisiteJours,
    Long nbMembres,
    Integer nombreCredits,
    Integer creditsUtilises

) {}