package com.loyalty.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdatePasswordRequest(

    @NotBlank(message = "Le mot de passe actuel est obligatoire")
    String motDePasseActuel,

    @NotBlank(message = "Le nouveau mot de passe est obligatoire")
    String nouveauMotDePasse,

    @NotBlank(message = "La confirmation est obligatoire")
    String confirmMotDePasse

) {}