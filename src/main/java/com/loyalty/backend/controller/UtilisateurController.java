package com.loyalty.backend.controller;

import org.springframework.web.bind.annotation.*;

import com.loyalty.backend.dto.UtilisateurDTO;
import com.loyalty.backend.service.UtilisateurService;

import lombok.RequiredArgsConstructor;

import java.util.List;
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    @GetMapping
    public List<UtilisateurDTO> getAll() {
        return utilisateurService.findAll();
    }

    @GetMapping("/{id}")
    public UtilisateurDTO getById(@PathVariable Integer id) {
        return utilisateurService.findById(id);
    }
}