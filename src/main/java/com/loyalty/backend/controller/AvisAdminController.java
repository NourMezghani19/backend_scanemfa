package com.loyalty.backend.controller;

import com.loyalty.backend.dto.AvisAdminDTO;
import com.loyalty.backend.service.AvisService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/avis/admin")
@RequiredArgsConstructor
public class AvisAdminController {

    private final AvisService avisService;

    @GetMapping
    public List<AvisAdminDTO> getAll() {
        return avisService.findAllForAdmin();
    }

    @PutMapping("/{id}/publier")
    public ResponseEntity<?> publier(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(avisService.publier(id));
        } catch (EntityNotFoundException e) {
            return notFound(e.getMessage());
        }
    }

    @PutMapping("/{id}/refuser")
    public ResponseEntity<?> refuser(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(avisService.refuser(id));
        } catch (EntityNotFoundException e) {
            return notFound(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        try {
            avisService.deleteAsAdmin(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return notFound(e.getMessage());
        }
    }

    private ResponseEntity<?> notFound(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", message));
    }
}