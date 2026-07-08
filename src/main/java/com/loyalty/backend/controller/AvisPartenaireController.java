package com.loyalty.backend.controller;

import com.loyalty.backend.dto.AvisCreateRequest;
import com.loyalty.backend.dto.AvisPartenaireDTO;
import com.loyalty.backend.dto.AvisUpdateRequest;
import com.loyalty.backend.exception.AvisAccessDeniedException;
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
@RequestMapping("/api/avis")
@RequiredArgsConstructor
public class AvisPartenaireController {

    private final AvisService avisService;

    @GetMapping("/partenaire/{idPartenaire}")
    public List<AvisPartenaireDTO> getByPartenaire(@PathVariable Integer idPartenaire) {
        return avisService.findByPartenaire(idPartenaire);
    }

    @PostMapping("/partenaire/{idPartenaire}")
    public ResponseEntity<?> create(@PathVariable Integer idPartenaire,
                                     @RequestBody AvisCreateRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(avisService.create(idPartenaire, request));
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (EntityNotFoundException e) {
            return notFound(e.getMessage());
        }
    }

    @PutMapping("/{idAvis}")
    public ResponseEntity<?> update(@PathVariable Integer idAvis,
                                     @RequestParam Integer idPartenaire,
                                     @RequestBody AvisUpdateRequest request) {
        try {
            return ResponseEntity.ok(avisService.update(idAvis, idPartenaire, request));
        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (EntityNotFoundException e) {
            return notFound(e.getMessage());
        } catch (AvisAccessDeniedException e) {
            return forbidden(e.getMessage());
        }
    }

    @DeleteMapping("/{idAvis}")
    public ResponseEntity<?> delete(@PathVariable Integer idAvis,
                                     @RequestParam Integer idPartenaire) {
        try {
            avisService.delete(idAvis, idPartenaire);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return notFound(e.getMessage());
        } catch (AvisAccessDeniedException e) {
            return forbidden(e.getMessage());
        }
    }

    private ResponseEntity<?> badRequest(String message) {
        return ResponseEntity.badRequest().body(Map.of("message", message));
    }

    private ResponseEntity<?> notFound(String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", message));
    }

    private ResponseEntity<?> forbidden(String message) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", message));
    }
}