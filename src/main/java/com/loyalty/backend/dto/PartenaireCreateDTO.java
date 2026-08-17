package com.loyalty.backend.dto;

public record PartenaireCreateDTO(
    String nomEtablissement,
    Integer idSecteurActivite,
    Integer idMode,
    String adresse,
    String emailContact,
    String numTelephone,
    String logo
) {}