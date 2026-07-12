package com.loyalty.backend.controller;

import org.springframework.web.bind.annotation.*;

import com.loyalty.backend.dto.UtilisateurDTO;
import com.loyalty.backend.dto.UtilisateurPartenaireDTO;
import com.loyalty.backend.service.UtilisateurService;
import com.loyalty.backend.service.UtilisateurPartenaireService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;
    private final UtilisateurPartenaireService utilisateurPartenaireService;

    @GetMapping("/partenaire/{idPartenaire}")
    public Page<UtilisateurPartenaireDTO> getByPartenaire(
            @PathVariable Integer idPartenaire,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return utilisateurPartenaireService.findByPartenaire(idPartenaire, search, pageable);
    }

    @GetMapping
    public List<UtilisateurDTO> getAll() {
        return utilisateurService.findAll();
    }

    @GetMapping("/{id}")
    public UtilisateurDTO getById(@PathVariable Integer id) {
        return utilisateurService.findById(id);
    }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        utilisateurService.delete(id);
    }
   
}