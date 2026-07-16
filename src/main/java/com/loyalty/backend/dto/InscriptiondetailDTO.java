package com.loyalty.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record InscriptiondetailDTO(
    Integer idInscription,
    Integer idUtilisateur,
    String nom,
    String prenom,
    String email,
    String telephone,
    LocalDateTime dateInscription,
    String statutInscription,   // ACTIF / INACTIF — accès de CE membre
    Integer idAbonnement,       // null si aucun abonnement rattaché
    String typeAbonnementNom,
    String statutAbonnement,    // ACTIF / SUSPENDU / EXPIRE — le plan lui-même
    LocalDate abonnementDateDebut,
    LocalDate abonnementDateFin,
    Float abonnementPrix
) {}