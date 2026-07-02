// controller/AbonnementController.java
package com.loyalty.backend.controller;

import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.service.AbonnementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
@RequiredArgsConstructor
public class AbonnementController {

    private final AbonnementService abonnementService;

    @GetMapping
    public List<Abonnement> getAll() {
        return abonnementService.findAll();
    }

    @GetMapping("/{id}")
    public Abonnement getById(@PathVariable Integer id) {
        return abonnementService.findById(id);
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public List<Abonnement> getByUtilisateur(@PathVariable Integer idUtilisateur) {
        return abonnementService.findByUtilisateur(idUtilisateur);
    }

    @GetMapping("/partenaire/{idPartenaire}/actifs")
    public List<Abonnement> getActifsByPartenaire(@PathVariable Integer idPartenaire) {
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