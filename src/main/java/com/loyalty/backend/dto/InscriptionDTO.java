package com.loyalty.backend.dto;

import java.time.LocalDateTime;

public record InscriptionDTO(
    Integer idInscription,
    UtilisateurDTO utilisateur,
    PartenaireDTO partenaire,
    LocalDateTime dateInscription,
    CodeReferenceDTO statutInscription
) {}