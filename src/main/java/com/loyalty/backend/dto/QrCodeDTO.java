package com.loyalty.backend.dto;

import java.time.LocalDateTime;

public record QrCodeDTO(
    Integer idQr,
    UtilisateurDTO utilisateur,
    PartenaireDTO partenaire,
    String codeChiffre,
    CodeReferenceDTO etat,
    LocalDateTime dateGeneration,
    LocalDateTime dateExpiration
) {}