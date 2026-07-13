package com.loyalty.backend.dto;

public record PartenaireCreateDTO(
    String nomEtablissement,
    String secteurActivite,
    String adresse,
    String emailContact,
    String numTelephone,
    String logo
) {}