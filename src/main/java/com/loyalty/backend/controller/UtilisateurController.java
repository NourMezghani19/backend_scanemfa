package com.loyalty.backend.controller;

import org.springframework.web.bind.annotation.RestController;

import com.loyalty.backend.model.Utilisateur;
import com.loyalty.backend.service.UtilisateurService;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    @GetMapping("path")
    public String getMethodName(@RequestParam String param) {
        return new String();
    }
    @GetMapping
    public List<Utilisateur> getAll() {
        return utilisateurService.findAll();
    }

    @GetMapping("/{id}")
    public Utilisateur getById(@PathVariable Integer id) {
        return utilisateurService.findById(id);
    }
 
}