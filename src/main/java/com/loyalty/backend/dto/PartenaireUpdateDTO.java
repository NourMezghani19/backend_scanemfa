package com.loyalty.backend.dto;

public record PartenaireUpdateDTO(
    String nomEtablissement,
    Integer idSecteurActivite,
    Integer idMode,
    String adresse,
    String emailContact,
    String numTelephone
) {}