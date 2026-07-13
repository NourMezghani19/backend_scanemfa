package com.loyalty.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.loyalty.backend.dto.UpdatePasswordRequest;
import com.loyalty.backend.dto.UpdateUtilisateurRequest;
import com.loyalty.backend.dto.UtilisateurDTO;
import com.loyalty.backend.dto.UtilisateurPartenaireDTO;
import com.loyalty.backend.service.UtilisateurPartenaireService;
import com.loyalty.backend.service.UtilisateurService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final UtilisateurPartenaireService utilisateurPartenaireService;

    @GetMapping("/partenaire/{idPartenaire}")
    public Page<UtilisateurPartenaireDTO> getByPartenaire(
            @PathVariable Integer idPartenaire,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return utilisateurPartenaireService.findByPartenaire(idPartenaire, search, pageable);
    }

    @GetMapping
    public List<UtilisateurDTO> getAll() {
        return utilisateurService.findAll();
    }

    @GetMapping("/{id}")
    public UtilisateurDTO getById(@PathVariable Integer id) {
        return utilisateurService.findById(id);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        utilisateurService.delete(id);
    }
   

    @PutMapping("/{id}")
    public ResponseEntity<?> updateInfos(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateUtilisateurRequest request,
            Authentication authentication) {

        if (!isOwner(authentication, id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Vous n'êtes pas autorisé à modifier ce profil"));
        }

        try {
            UtilisateurDTO updated = utilisateurService.updateInfos(id, request);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<?> updatePassword(
            @PathVariable Integer id,
            @Valid @RequestBody UpdatePasswordRequest request,
            Authentication authentication) {

        if (!isOwner(authentication, id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Vous n'êtes pas autorisé à modifier ce profil"));
        }

        try {
            utilisateurService.updatePassword(id, request);
            return ResponseEntity.ok(Map.of("message", "Mot de passe modifié avec succès"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Vérifie que l'utilisateur authentifié correspond bien à l'id de l'URL.
     * L'identité stockée dans le SecurityContext est du type "UTILISATEUR:5".
     */
    private boolean isOwner(Authentication authentication, Integer id) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return false;
        }
        String identite = authentication.getPrincipal().toString(); // ex: "UTILISATEUR:5"
        String[] parts = identite.split(":");
        if (parts.length != 2 || !"UTILISATEUR".equals(parts[0])) {
            return false;
        }
        try {
            Integer connectedId = Integer.parseInt(parts[1]);
            return connectedId.equals(id);
        } catch (NumberFormatException e) {
            return false;
        }
    }
}