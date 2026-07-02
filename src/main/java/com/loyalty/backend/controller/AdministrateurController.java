// controller/AdministrateurController.java
package com.loyalty.backend.controller;

import com.loyalty.backend.model.Administrateur;
import com.loyalty.backend.service.AdministrateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/administrateurs")
@RequiredArgsConstructor
public class AdministrateurController {

    private final AdministrateurService administrateurService;

    @GetMapping
    public List<Administrateur> getAll() {
        return administrateurService.findAll();
    }

    @GetMapping("/{id}")
    public Administrateur getById(@PathVariable Integer id) {
        return administrateurService.findById(id);
    }
}