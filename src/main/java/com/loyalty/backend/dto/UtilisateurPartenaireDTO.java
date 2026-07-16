package com.loyalty.backend.dto;

import java.time.LocalDateTime;

public record UtilisateurPartenaireDTO(
    Integer idInscription,
    Integer idUtilisateur,
    String nom,
    String prenom,
    String email,
    String telephone,
    LocalDateTime dateInscription,
    boolean actif,
    AbonnementResumeDTO abonnement
) {}