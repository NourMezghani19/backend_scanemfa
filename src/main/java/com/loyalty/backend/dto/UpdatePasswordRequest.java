package com.loyalty.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdatePasswordRequest(

    @NotBlank(message = "Le mot de passe actuel est obligatoire")
    String motDePasseActuel,

    @NotBlank(message = "Le nouveau mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    String nouveauMotDePasse,

    @NotBlank(message = "La confirmation est obligatoire")
    String confirmMotDePasse

) {}