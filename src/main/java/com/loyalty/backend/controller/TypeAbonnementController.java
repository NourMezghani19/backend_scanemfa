package com.loyalty.backend.controller;

import com.loyalty.backend.dto.TypeAbonnementCreateRequest;
import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.dto.TypeAbonnementUpdateRequest;
import com.loyalty.backend.service.TypeAbonnementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TypeAbonnementDTO create(@RequestBody TypeAbonnementCreateRequest request) {
        return typeAbonnementService.create(request);
    }

    @PutMapping("/{id}")
    public TypeAbonnementDTO update(
            @PathVariable Integer id,
            @RequestBody TypeAbonnementUpdateRequest request) {
        return typeAbonnementService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Integer id,
            @RequestParam(name = "force", defaultValue = "false") boolean force) {
        typeAbonnementService.delete(id, force);
    }
}