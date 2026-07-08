package com.loyalty.backend.dto;

import java.time.LocalDateTime;

public record AvisPartenaireDTO(
    Integer idAvis,
    Integer note,
    String commentaire,
    LocalDateTime dateAvis,
    CodeReferenceDTO statutAvis
) {}