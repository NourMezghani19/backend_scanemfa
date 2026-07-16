package com.loyalty.backend.dto;

import java.time.LocalDate;

public record AbonnementResumeDTO(
    Integer idAbonnement,
    String typeNom,
    String statutAbrev,
    LocalDate dateFin
) {}