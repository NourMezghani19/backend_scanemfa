// controller/TypeAbonnementController.java
package com.loyalty.backend.controller;

import com.loyalty.backend.model.TypeAbonnement;
import com.loyalty.backend.service.TypeAbonnementService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/types-abonnement")
@RequiredArgsConstructor
public class TypeAbonnementController {

    private final TypeAbonnementService typeAbonnementService;

    @GetMapping
    public List<TypeAbonnement> getAll() {
        return typeAbonnementService.findAll();
    }

    @GetMapping("/{id}")
    public TypeAbonnement getById(@PathVariable Integer id) {
        return typeAbonnementService.findById(id);
    }

    @GetMapping("/partenaire/{idPartenaire}")
    public List<TypeAbonnement> getByPartenaire(@PathVariable Integer idPartenaire) {
        return typeAbonnementService.findByPartenaire(idPartenaire);
    }
}