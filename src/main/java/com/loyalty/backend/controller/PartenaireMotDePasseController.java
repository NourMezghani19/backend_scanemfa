package com.loyalty.backend.controller;

import com.loyalty.backend.service.PartenaireMotDePasseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/partenaire/mot-de-passe-oublie")
@RequiredArgsConstructor
public class PartenaireMotDePasseController {

    private final PartenaireMotDePasseService motDePasseService;

    @PostMapping("/demande")
    public ResponseEntity<Void> demanderCode(@Valid @RequestBody DemandeCodeRequest request) {
        motDePasseService.genererEtEnvoyerCode(request.email());
        // Toujours 200 même si l'email n'existe pas, pour ne pas divulguer
        // l'existence d'un compte.
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verifier-code")
    public ResponseEntity<Void> verifierCode(@Valid @RequestBody VerifierCodeRequest request) {
        motDePasseService.verifierCode(request.email(), request.code());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reinitialiser")
    public ResponseEntity<Void> reinitialiser(@Valid @RequestBody ReinitialiserRequest request) {
        motDePasseService.verifierCodeEtReinitialiser(
                request.email(), request.code(), request.nouveauMotDePasse());
        return ResponseEntity.ok().build();
    }

    public record DemandeCodeRequest(
            @NotBlank @Email String email
    ) {}

    public record VerifierCodeRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 6) String code
    ) {}

    public record ReinitialiserRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 6) String code,
            @NotBlank @Size(min = 8) String nouveauMotDePasse
    ) {}
}