package com.loyalty.backend.controller;

import com.loyalty.backend.dto.*;
import com.loyalty.backend.mapper.AdministrateurMapper;
import com.loyalty.backend.mapper.PartenaireMapper;
import com.loyalty.backend.mapper.UtilisateurMapper;
import com.loyalty.backend.model.Administrateur;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.model.Utilisateur;
import com.loyalty.backend.repository.AdministrateurRepository;
import com.loyalty.backend.repository.PartenaireRepository;
import com.loyalty.backend.repository.UtilisateurRepository;
import com.loyalty.backend.service.SessionService;

import org.apache.commons.codec.digest.DigestUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AdministrateurRepository administrateurRepository;
    private final PartenaireRepository partenaireRepository;
    private final UtilisateurRepository utilisateurRepository;

    private final SessionService sessionService;
    @PostMapping("/admin/login")
    public ResponseEntity<?> loginAdmin(@RequestBody LoginRequest request) {
        Optional<Administrateur> admin = administrateurRepository.findByEmail(request.getEmail());

        if (admin.isEmpty() || !DigestUtils.sha256Hex(request.getMotDePasse()).equals(admin.get().getMotDePasse())) {
            return unauthorized();
        }

        String token = UUID.randomUUID().toString();
        sessionService.put(token, "ADMIN:" + admin.get().getIdAdmin());

        return ResponseEntity.ok(new AdminLoginResponse(token, AdministrateurMapper.toDTO(admin.get())));
    }

    @PostMapping("/partenaire/login")
    public ResponseEntity<?> loginPartenaire(@RequestBody LoginRequest request) {
        Optional<Partenaire> partenaire = partenaireRepository.findByEmailContact(request.getEmail());

        if (partenaire.isEmpty() || !DigestUtils.sha256Hex(request.getMotDePasse()).equals(partenaire.get().getMotDePasse())) {
            return unauthorized();
        }

        String token = UUID.randomUUID().toString();
        sessionService.put(token, "PARTENAIRE:" + partenaire.get().getIdPartenaire());

        return ResponseEntity.ok(new PartenaireLoginResponse(token, PartenaireMapper.toDTO(partenaire.get())));
    }

    @PostMapping("/utilisateur/login")
    public ResponseEntity<?> loginUtilisateur(@RequestBody LoginRequest request) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(request.getEmail());

        if (utilisateur.isEmpty() || !DigestUtils.sha256Hex(request.getMotDePasse()).equals(utilisateur.get().getMotDePasse())) {
            return unauthorized();
        }

        String token = UUID.randomUUID().toString();
        sessionService.put(token, "UTILISATEUR:" + utilisateur.get().getIdUtilisateur());

        return ResponseEntity.ok(new UtilisateurLoginResponse(token, UtilisateurMapper.toDTO(utilisateur.get())));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token != null) {
            sessionService.remove(token.replace("Bearer ", ""));
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Identifiant ou mot de passe incorrect"));
    }
}