package com.loyalty.backend.dto;

import java.time.LocalDate;

public record AbonnementDTO(
    Integer idAbonnement,
    UtilisateurDTO utilisateur,
    PartenaireDTO partenaire,
    TypeAbonnementDTO typeAbonnement,
    LocalDate dateDebut,
    LocalDate dateFin,
    CodeReferenceDTO statutAbonnement,
    Float prix,
    String description,
    long dureeVisiteJours
) {}