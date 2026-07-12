package com.loyalty.backend.dto;

import java.time.LocalDateTime;

public record PartenaireDTO(
    Integer idPartenaire,
    String nomEtablissement,
    String secteurActivite,
    String adresse,
    String emailContact,
    String numTelephone,
    String logo,
    LocalDateTime dateCreation
) {} 
