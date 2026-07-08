package com.loyalty.backend.dto;

import java.time.LocalDateTime;

public record AvisDTO(
    Integer idAvis,
    String nomEtablissement,
    Integer note,
    String commentaire,
    LocalDateTime dateAvis
) {}