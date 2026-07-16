package com.loyalty.backend.controller;

import com.loyalty.backend.dto.InscriptiondetailDTO;
import com.loyalty.backend.service.InscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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
}