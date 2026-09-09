package com.loyalty.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AbonnementDTO(
    Integer idAbonnement,
    PartenaireDTO partenaire,
    TypeAbonnementDTO typeAbonnement,
    String titre,               // libellé libre : titre du film, nom du concert, nom+ville du parking...
    LocalDate dateDebut,
    LocalDate dateFin,
    LocalTime heureDebut,
    LocalTime heureFin,
    CodeReferenceDTO statutAbonnement,
    Float prix,
    String description,
    Integer nbUtilisationsMax,
    Long dureeVisiteJours,
    Long nbMembres
) {}