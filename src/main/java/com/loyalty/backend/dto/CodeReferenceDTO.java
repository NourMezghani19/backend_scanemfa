package com.loyalty.backend.dto;

public record CodeReferenceDTO(
    Integer idRef,
    String refDomaine,
    String refAbrev,
    String refValeur
) {}