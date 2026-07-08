package com.loyalty.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record RegisterRequest(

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
    String telephone,

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    String motDePasse,

    @NotBlank(message = "La confirmation du mot de passe est obligatoire")
    String confirmMotDePasse

) {}