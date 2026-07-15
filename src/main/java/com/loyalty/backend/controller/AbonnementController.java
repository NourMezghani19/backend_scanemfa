package com.loyalty.backend.controller;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.service.AbonnementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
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
        
    // Route utilisée par ListeAbonnements.jsx pour récupérer les abonnements actifs d'un partenaire
    @GetMapping("/partenaire/{idPartenaire}/actifs")
    public List<AbonnementDTO> getActifsByPartenaire(@PathVariable Integer idPartenaire) {
        return abonnementService.findByPartenaire(idPartenaire);
    }

    @GetMapping("/{id}/est-valide")
    public boolean estValide(@PathVariable Integer id) {
        return abonnementService.verifierValidite(id);
    }

    @GetMapping("/{id}/jours-restants")
    public long getJoursRestants(@PathVariable Integer id) {
        return abonnementService.getJoursRestants(id);
    }

    @PostMapping
    public AbonnementDTO create(@RequestBody AbonnementDTO dto) {
        return abonnementService.save(dto);
    }

    // Modification d'un abonnement existant
    @PutMapping("/{id}")
    public AbonnementDTO update(@PathVariable Integer id, @RequestBody AbonnementDTO dto) {
        return abonnementService.update(id, dto);
    }

    // Changement de statut (Activer / Désactiver) sans passer par un PUT complet
    @PatchMapping("/{id}/statut")
    public AbonnementDTO changerStatut(@PathVariable Integer id, @RequestParam String statut) {
        return abonnementService.changerStatut(id, statut);
    }

    // Suppression d'un abonnement
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        abonnementService.delete(id);
    }
}
