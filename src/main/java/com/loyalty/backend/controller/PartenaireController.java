package com.loyalty.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.loyalty.backend.dto.ChangePasswordRequest;
import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.PartenaireCreateDTO;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.dto.PartenaireUpdateDTO;
import com.loyalty.backend.dto.SecteurDTO;
import com.loyalty.backend.dto.VerificationEmailDTO;
import com.loyalty.backend.service.UtilisateurService;
import com.loyalty.backend.service.PartenaireService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/partenaires")
@RequiredArgsConstructor
public class PartenaireController {

    private final PartenaireService partenaireService;
    private final UtilisateurService utilisateurService;  // <-- ajouté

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

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<PartenaireDTO> create(
            @RequestPart("data") PartenaireCreateDTO request,
            @RequestPart(value = "logo", required = false) MultipartFile logo) {
        PartenaireDTO created = partenaireService.create(request, logo);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        partenaireService.delete(id);
        return ResponseEntity.noContent().build();
    }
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
   @GetMapping("/secteurs")
    public List<SecteurDTO> getSecteurs() {
        return partenaireService.findAllSecteurs();
    }

    @GetMapping("/modes")
    public List<CodeReferenceDTO> getModes() {
        return partenaireService.findAllModes();
    }
}