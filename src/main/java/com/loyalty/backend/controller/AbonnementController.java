package com.loyalty.backend.controller;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.dto.ReactivationAbonnementDTO;
import com.loyalty.backend.service.AbonnementService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
@RequiredArgsConstructor
public class AbonnementController {

    private final AbonnementService abonnementService;

    @GetMapping
    public List<AbonnementDTO> getAll() {
        return abonnementService.findAll();
    }

    @GetMapping("/{id}")
    public AbonnementDTO getById(@PathVariable Integer id) {
        return abonnementService.findById(id);
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public List<AbonnementDTO> getByUtilisateur(@PathVariable Integer idUtilisateur) {
        return abonnementService.findByUtilisateur(idUtilisateur);
    }

    /**
     * Tous les abonnements d'un partenaire (Historique / Tous statuts)
     */
    @GetMapping("/partenaire/{idPartenaire}")
    public List<AbonnementDTO> getByPartenaire(@PathVariable Integer idPartenaire) {
        return abonnementService.findByPartenaire(idPartenaire);
    }

    /**
     * Uniquement les abonnements ACTIFS et NON EXPIRÉS du partenaire (Pour la modal React)
     */
    @GetMapping("/partenaire/{idPartenaire}/actifs")
    public ResponseEntity<List<AbonnementDTO>> getAbonnementsActifsParPartenaire(@PathVariable Integer idPartenaire) {
        // CORRECTION : Appel de la méthode dédiée aux actifs au lieu de findByPartenaire
        return ResponseEntity.ok(abonnementService.findActifsByPartenaire(idPartenaire));
    }

    /*@GetMapping("/{id}/est-valide")
    public boolean estValide(@PathVariable Integer id) {
        return abonnementService.verifierValidite(id);
    }

    @GetMapping("/{id}/jours-restants")
    public long getJoursRestants(@PathVariable Integer id) {
        return abonnementService.getJoursRestants(id);
    }*/

    @PostMapping
    public AbonnementDTO create(@RequestBody AbonnementDTO dto) {
        return abonnementService.save(dto);
    }

    @PutMapping("/{id}")
    public AbonnementDTO update(@PathVariable Integer id, @RequestBody AbonnementDTO dto) {
        return abonnementService.update(id, dto);
    }

   @PatchMapping("/{id}/statut/{statut}")
public ResponseEntity<?> changerStatut(
        @PathVariable Integer id,
        @PathVariable String statut) {

    try {
        AbonnementDTO dto = abonnementService.changerStatut(id, statut);
        return ResponseEntity.ok(dto);
    } catch (IllegalStateException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }
}

  @PatchMapping("/{id}/reactiver")
public ResponseEntity<?> reactiver(@PathVariable Integer id, @RequestBody ReactivationAbonnementDTO request) {
    try {
        AbonnementDTO dto = abonnementService.reactiver(id, request);
        return ResponseEntity.ok(dto);
    } catch (IllegalStateException | IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
    }
}

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        abonnementService.delete(id);
    }
}