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

    @GetMapping("/partenaire/{idPartenaire}/actifs")
    public List<AbonnementDTO> getActifsByPartenaire(@PathVariable Integer idPartenaire) {
        return abonnementService.findAbonnementsActifs(idPartenaire);
    }

    @GetMapping("/{id}/est-valide")
    public boolean estValide(@PathVariable Integer id) {
        return abonnementService.verifierValidite(id);
    }

    @GetMapping("/{id}/jours-restants")
    public long getJoursRestants(@PathVariable Integer id) {
        return abonnementService.getJoursRestants(id);
    }
}