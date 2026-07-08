package com.loyalty.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UpdateUtilisateurRequest(

    @NotBlank(message = "Le nom est obligatoire")
    String nom,

    @NotBlank(message = "Le prénom est obligatoire")
    String prenom,

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    String email,

    @NotBlank(message = "Le sexe est obligatoire")
    @Pattern(regexp = "H|F", message = "Sexe invalide (H ou F attendu)")
    String sexe,

    @NotNull(message = "La date de naissance est obligatoire")
    @Past(message = "La date de naissance doit être dans le passé")
    LocalDate dateNaissance,

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^\\d{8}$", message = "Le téléphone doit contenir exactement 8 chiffres")
    String telephone

) {}