package com.loyalty.backend.controller;

import com.loyalty.backend.dto.AdministrateurDTO;
import com.loyalty.backend.service.AdministrateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/administrateurs")
@RequiredArgsConstructor
public class AdministrateurController {

    private final AdministrateurService administrateurService;

    @GetMapping
    public List<AdministrateurDTO> getAll() {
        return administrateurService.findAll();
    }

    @GetMapping("/{id}")
    public AdministrateurDTO getById(@PathVariable Integer id) {
        return administrateurService.findById(id);
    }
}