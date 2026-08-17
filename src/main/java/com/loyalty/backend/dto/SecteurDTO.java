package com.loyalty.backend.dto;

public record SecteurDTO(
    Integer idRef,
    String refAbrev,
    String refValeur,
    CodeReferenceDTO modeDefaut   // null si le secteur n'a pas encore de mode par défaut
) {}