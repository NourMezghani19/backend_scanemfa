package com.loyalty.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UtilisateurDTO(
    Integer idUtilisateur,
    String nom,
    String prenom,
    String email,
    String telephone,
    LocalDate dateNaissance,
    LocalDateTime dateInscription,
    CodeReferenceDTO genre
) {}