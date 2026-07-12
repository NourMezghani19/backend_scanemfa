package com.loyalty.backend.dto;

public record PartenaireUpdateDTO(
    String nomEtablissement,
    String secteurActivite,
    String adresse,
    String emailContact,
    String numTelephone
) {}