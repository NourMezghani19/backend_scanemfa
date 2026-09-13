package com.loyalty.backend.controller;

import com.loyalty.backend.dto.ScanRequest;
import com.loyalty.backend.dto.SessionPointageDTO;
import com.loyalty.backend.service.SessionPointageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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
    @GetMapping("/partenaire/{idPartenaire}/periode")
public List<SessionPointageDTO> getByPeriode(
        @PathVariable Integer idPartenaire,
        @RequestParam("debut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
        @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
    return sessionPointageService.findByPartenaireAndPeriode(idPartenaire, debut, fin);
}

    @PostMapping("/scan")
    public ResponseEntity<?> scanner(@RequestParam Integer idPartenaire,
                                      @RequestBody ScanRequest request) {
        try {
            SessionPointageDTO session = sessionPointageService.enregistrerScan(idPartenaire, request.codeChiffre());
            String type;
            if (session.heureSortie() != null) {
                type = "SORTIE";
            } else if (session.heureReprise() != null) {
                type = "REPRISE";
            } else if (session.heurePause() != null) {
                type = "PAUSE";
            } else {
                type = "ENTREE";
            }
            return ResponseEntity.ok(Map.of(
                    "session", session,
                    "type", type
            ));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }

}