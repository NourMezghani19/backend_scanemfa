package com.loyalty.backend.controller;

import com.loyalty.backend.dto.InscriptionDTO;
import com.loyalty.backend.service.InscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/inscriptions")
@RequiredArgsConstructor
public class InscriptionController {

    private final InscriptionService inscriptionService;

    @GetMapping
    public List<InscriptionDTO> getAll() {
        return inscriptionService.findAll();
    }

    @GetMapping("/{id}")
    public InscriptionDTO getById(@PathVariable Integer id) {
        return inscriptionService.findById(id);
    }

    @GetMapping("/partenaire/{idPartenaire}")
    public List<InscriptionDTO> getByPartenaire(@PathVariable Integer idPartenaire) {
        return inscriptionService.findByPartenaire(idPartenaire);
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public List<InscriptionDTO> getByUtilisateur(@PathVariable Integer idUtilisateur) {
        return inscriptionService.findByUtilisateur(idUtilisateur);
    }
}