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
    String statutInscription,   
    Integer idAbonnement,      
    String typeAbonnementNom,
    String statutAbonnement,    
    LocalDate abonnementDateDebut,
    LocalDate abonnementDateFin,
    Float abonnementPrix
) {}