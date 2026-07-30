package com.loyalty.backend.dto;

import java.time.LocalDate;

public record ReactivationAbonnementDTO(
        LocalDate dateDebut,
        LocalDate dateFin
) {
}