package com.loyalty.backend.dto;

public record PartenaireCreateDTO(
    String nomEtablissement,
    Integer idSecteurActivite,
    Integer idModePointage,
    String adresse,
    String emailContact,
    String numTelephone,
    String logo
) {}