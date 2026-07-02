package com.loyalty.backend.controller;

import com.loyalty.backend.dto.TypeAbonnementDTO;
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
    public List<TypeAbonnementDTO> getAll() {
        return typeAbonnementService.findAll();
    }

    @GetMapping("/{id}")
    public TypeAbonnementDTO getById(@PathVariable Integer id) {
        return typeAbonnementService.findById(id);
    }

    @GetMapping("/partenaire/{idPartenaire}")
    public List<TypeAbonnementDTO> getByPartenaire(@PathVariable Integer idPartenaire) {
        return typeAbonnementService.findByPartenaire(idPartenaire);
    }
}