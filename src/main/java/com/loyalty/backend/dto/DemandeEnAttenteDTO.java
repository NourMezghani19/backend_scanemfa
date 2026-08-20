package com.loyalty.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DemandeEnAttenteDTO(
    Integer idInscription,
    Integer idPartenaire,
    String nomPartenaire,
    Integer idAbonnement,
    String typeAbonnementNom,
    String statutAbonnement, // Null si ni HORODATE ni BILLET_UNIQUE
    LocalDate abonnementDateDebut,
    LocalDate abonnementDateFin,
    Float abonnementPrix,
    LocalDateTime dateInscription
) {}