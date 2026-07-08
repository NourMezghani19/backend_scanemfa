package com.loyalty.backend.controller;

import com.loyalty.backend.dto.SessionPointageDTO;
import com.loyalty.backend.service.SessionPointageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionPointageController {

    private final SessionPointageService sessionPointageService;

    @GetMapping("/partenaire/{idPartenaire}")
public List<SessionPointageDTO> getAll(@PathVariable Integer idPartenaire) {
    return sessionPointageService.findByPartenaire(idPartenaire);
}

    @GetMapping("/{id}")
    public SessionPointageDTO getById(@PathVariable Integer id) {
        return sessionPointageService.findById(id);
    }

   
}