package com.loyalty.backend.dto;

public record ResetPasswordRequest(
        String email,
        String code,
        String nouveauMotDePasse,
        String confirmMotDePasse
) {}