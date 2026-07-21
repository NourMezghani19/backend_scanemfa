package com.loyalty.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.loyalty.backend.dto.ChangePasswordRequest;
import com.loyalty.backend.dto.PartenaireCreateDTO;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.dto.PartenaireUpdateDTO;
import com.loyalty.backend.dto.VerificationEmailDTO;
import com.loyalty.backend.service.PartenaireService;
import com.loyalty.backend.service.UtilisateurService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/partenaires")
@RequiredArgsConstructor
public class PartenaireController {

    private final PartenaireService partenaireService;
    private final UtilisateurService utilisateurService;

    @GetMapping
    public List<PartenaireDTO> getAll() {
        return partenaireService.findAll();
    }

    @GetMapping("/{id}")
    public PartenaireDTO getById(@PathVariable Integer id) {
        return partenaireService.findById(id);
    }

    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    public PartenaireDTO update(
            @PathVariable Integer id,
            @RequestPart("data") PartenaireUpdateDTO dto,
            @RequestPart(value = "logo", required = false) MultipartFile logo) {
        return partenaireService.update(id, dto, logo);
    }

    @PutMapping("/{id}")
    public PartenaireDTO update(@PathVariable Integer id, @RequestBody PartenaireCreateDTO request) {
        return partenaireService.update(id, request);
    }

    @PutMapping("/{id}/mot-de-passe")
    public ResponseEntity<?> changerMotDePasse(
            @PathVariable Integer id,
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        String identite = (String) authentication.getPrincipal();
        String[] parts = identite.split(":");

        if (parts.length != 2 || !"PARTENAIRE".equals(parts[0])) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Action non autorisée.");
        }

        Integer idConnecte = Integer.valueOf(parts[1]);
        if (!idConnecte.equals(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Action non autorisée.");
        }

        try {
            partenaireService.changerMotDePasse(id, request.getAncienMotDePasse(), request.getNouveauMotDePasse());
            return ResponseEntity.ok().build();
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Ancien mot de passe incorrect.");
        }
    }

    @PostMapping
    public ResponseEntity<PartenaireDTO> create(@RequestBody PartenaireCreateDTO request) {
        PartenaireDTO created = partenaireService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        partenaireService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Vérifie si un compte utilisateur existe pour l'email donné, et si
     * le partenaire connecté a déjà un abonnement bloquant pour lui.
     * Utilisé par le formulaire "Ajouter un utilisateur" côté partenaire,
     * avant d'autoriser la saisie du type d'abonnement / prix / dates.
     *
     * GET /api/partenaires/verifier-email?email=client@mail.tn
     */
    @GetMapping("/verifier-email")
    public ResponseEntity<VerificationEmailDTO> verifierEmail(
            @RequestParam String email,
            Authentication authentication) {

        String identite = (String) authentication.getPrincipal();
        String[] parts = identite.split(":");
        Integer idPartenaire = (parts.length == 2 && "PARTENAIRE".equals(parts[0]))
                ? Integer.valueOf(parts[1])
                : null;

        VerificationEmailDTO resultat = utilisateurService.verifierEmail(email, idPartenaire);
        return ResponseEntity.ok(resultat);
    }
}