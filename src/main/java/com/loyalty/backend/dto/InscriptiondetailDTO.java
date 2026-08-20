package com.loyalty.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO représentant les détails d'une inscription.
 * L'annotation @JsonInclude garantit que les champs ayant la valeur 'null'
 * (comme statutAbonnement pour les modes sans statut) ne sont pas inclus dans le JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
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
    String statutAbonnement,    // Présent dans le JSON uniquement si NON NULL (HORODATE & BILLET_UNIQUE)
    LocalDate abonnementDateDebut,
    LocalDate abonnementDateFin,
    Float abonnementPrix
) {}