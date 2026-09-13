package com.loyalty.backend.dto;

public record PartenaireUpdateDTO(
    String nomEtablissement,
    Integer idSecteurActivite,
    Integer idModePointage,
    String adresse,
    String emailContact,
    String numTelephone
) {}