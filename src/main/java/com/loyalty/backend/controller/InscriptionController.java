package com.loyalty.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.loyalty.backend.dto.DemandeEnAttenteDTO;
import com.loyalty.backend.dto.DemandeInscriptionDTO;
import com.loyalty.backend.dto.InscriptiondetailDTO;
import com.loyalty.backend.service.InscriptionService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inscriptions")
@RequiredArgsConstructor
public class InscriptionController {

    private final InscriptionService inscriptionService;

    @GetMapping("/{id}")
    public InscriptiondetailDTO getById(@PathVariable Integer id) {
        return inscriptionService.findById(id);
    }

    @PatchMapping("/{id}/statut")
    public InscriptiondetailDTO toggleStatut(@PathVariable Integer id) {
        return inscriptionService.toggleStatutMembre(id);
    }

    @PatchMapping("/{id}/retirer-abonnement")
    public InscriptiondetailDTO retirerAbonnement(@PathVariable Integer id) {
        return inscriptionService.retirerAbonnement(id);
    }

    // ------------------------------------------------------------------
    // Flux demande / acceptation
    // ------------------------------------------------------------------

    /**
     * Le partenaire ajoute un utilisateur (déjà vérifié via
     * GET /api/utilisateurs/verifier-email) + choisit un type d'abonnement.
     * idPartenaire est déduit du token du partenaire connecté, jamais du body.
     */
    @PostMapping("/demande")
    public ResponseEntity<?> creerDemande(
            @RequestBody DemandeInscriptionDTO request,
            Authentication authentication) {

        Integer idPartenaire = extraireIdPartenaire(authentication);
        if (idPartenaire == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Action réservée aux partenaires connectés."));
        }

        try {
            InscriptiondetailDTO created = inscriptionService.creerDemande(idPartenaire, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            // Déjà inscrit / déjà une demande en cours chez ce partenaire
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    /** Liste des demandes en attente pour un utilisateur connecté (app Flutter). */
    @GetMapping("/utilisateur/{idUtilisateur}/en-attente")
    public List<DemandeEnAttenteDTO> getDemandesEnAttente(@PathVariable Integer idUtilisateur) {
        return inscriptionService.findDemandesEnAttente(idUtilisateur);
    }

    /** L'utilisateur accepte : abonnement + QR code sont activés/générés. */
    @PatchMapping("/{id}/accepter")
    public InscriptiondetailDTO accepterDemande(@PathVariable Integer id) {
        return inscriptionService.accepterDemande(id);
    }

    /** L'utilisateur refuse la demande. */
    @PatchMapping("/{id}/refuser")
    public InscriptiondetailDTO refuserDemande(@PathVariable Integer id) {
        return inscriptionService.refuserDemande(id);
    }

    /**
     * Même pattern que PartenaireController.changerMotDePasse : le principal
     * est une chaîne "ROLE:id" (ex: "PARTENAIRE:1"). Adapte si ton
     * Authentication.getPrincipal() est structuré différemment chez toi.
     */
    private Integer extraireIdPartenaire(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        String identite = authentication.getPrincipal().toString();
        String[] parts = identite.split(":");
        if (parts.length != 2 || !"PARTENAIRE".equals(parts[0])) {
            return null;
        }
        try {
            return Integer.valueOf(parts[1]);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}