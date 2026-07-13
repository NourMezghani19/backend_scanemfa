package com.loyalty.backend.dto;

import java.time.LocalDateTime;

public record AvisAdminDTO(
    Integer idAvis,
    PartenaireDTO partenaire,
    Integer note,
    String commentaire,
    LocalDateTime dateAvis,
    CodeReferenceDTO statutAvis
) {}