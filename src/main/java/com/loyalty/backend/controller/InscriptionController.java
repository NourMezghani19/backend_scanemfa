// controller/InscriptionController.java
package com.loyalty.backend.controller;

import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.service.InscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscriptions")
@RequiredArgsConstructor
public class InscriptionController {

    private final InscriptionService inscriptionService;

    @GetMapping
    public List<Inscription> getAll() {
        return inscriptionService.findAll();
    }

    @GetMapping("/{id}")
    public Inscription getById(@PathVariable Integer id) {
        return inscriptionService.findById(id);
    }

    @GetMapping("/partenaire/{idPartenaire}")
    public List<Inscription> getByPartenaire(@PathVariable Integer idPartenaire) {
        return inscriptionService.findByPartenaire(idPartenaire);
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public List<Inscription> getByUtilisateur(@PathVariable Integer idUtilisateur) {
        return inscriptionService.findByUtilisateur(idUtilisateur);
    }
}