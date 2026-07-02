// controller/PartenaireController.java
package com.loyalty.backend.controller;

import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.service.PartenaireService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/partenaires")
@RequiredArgsConstructor
public class PartenaireController {

    private final PartenaireService partenaireService;

    @GetMapping
    public List<Partenaire> getAll() {
        return partenaireService.findAll();
    }

    @GetMapping("/{id}")
    public Partenaire getById(@PathVariable Integer id) {
        return partenaireService.findById(id);
    }
}