// controller/SessionPointageController.java
package com.loyalty.backend.controller;

import com.loyalty.backend.model.SessionPointage;
import com.loyalty.backend.service.SessionPointageService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionPointageController {

    private final SessionPointageService sessionPointageService;

    @GetMapping
    public List<SessionPointage> getAll() {
        return sessionPointageService.findAll();
    }

    @GetMapping("/{id}")
    public SessionPointage getById(@PathVariable Integer id) {
        return sessionPointageService.findById(id);
    }

    @GetMapping("/partenaire/{idPartenaire}/periode")
    public List<SessionPointage> getByPeriode(
            @PathVariable Integer idPartenaire,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return sessionPointageService.findByPeriode(idPartenaire, debut, fin);
    }
}