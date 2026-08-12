package com.loyalty.backend.controller;

import com.loyalty.backend.dto.*;
import com.loyalty.backend.exception.FieldValidationException;
import com.loyalty.backend.mapper.AdministrateurMapper;
import com.loyalty.backend.mapper.PartenaireMapper;
import com.loyalty.backend.mapper.UtilisateurMapper;
import com.loyalty.backend.model.Administrateur;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.model.Utilisateur;
import com.loyalty.backend.repository.AdministrateurRepository;
import com.loyalty.backend.repository.CodeReferenceRepository;
import com.loyalty.backend.repository.PartenaireRepository;
import com.loyalty.backend.repository.UtilisateurRepository;
import com.loyalty.backend.service.EmailBienvenuMembreService;
import com.loyalty.backend.service.LoginValidator;
import com.loyalty.backend.service.PasswordResetService;
import com.loyalty.backend.service.SessionService;

import jakarta.validation.Valid;

import org.apache.commons.codec.digest.DigestUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AdministrateurRepository administrateurRepository;
    private final PartenaireRepository partenaireRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CodeReferenceRepository codeReferenceRepository;
    private final SessionService sessionService;
    private final EmailBienvenuMembreService emailBienvenuMembreService;
    private final PasswordResetService passwordResetService;

    @PostMapping("/admin/login")
    public ResponseEntity<?> loginAdmin(@Valid @RequestBody LoginRequest request) {
        // 1. Validation de FORMAT en amont (email bien formé, mot de passe non
        //    vide et >= 8 caractères).
        try {
            LoginValidator.validate(request.getEmail(), request.getMotDePasse());
        } catch (FieldValidationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getErrors());
        }

        Map<String, String> errors = new HashMap<>();

        // 2. Validation MÉTIER
        Optional<Administrateur> adminOpt = administrateurRepository.findByEmail(request.getEmail());
        if (adminOpt.isEmpty()) {
            errors.put("email", "Email incorrect ou inexistant.");
            errors.put("motDePasse", "Mot de passe incorrect.");
        } else {
            Administrateur admin = adminOpt.get();
            boolean passwordMatches = DigestUtils.sha256Hex(request.getMotDePasse())
                    .equals(admin.getMotDePasse());
            if (!passwordMatches) {
                errors.put("motDePasse", "Mot de passe incorrect.");
            }
        }

        if (!errors.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
        }

        // 3. Succès
        Administrateur admin = adminOpt.get();
        String token = UUID.randomUUID().toString();
        sessionService.put(token, "ADMIN:" + admin.getIdAdmin());

        return ResponseEntity.ok(new AdminLoginResponse(token, AdministrateurMapper.toDTO(admin)));
    }

    @PostMapping("/partenaire/login")
public ResponseEntity<?> loginPartenaire(@Valid @RequestBody LoginRequest request) {
    Map<String, String> errors = new HashMap<>();

    // 1. Vérification de l'email
    Optional<Partenaire> partenaireOpt = partenaireRepository.findByEmailContact(request.getEmail());
    if (partenaireOpt.isEmpty()) {
        errors.put("email", "Email incorrect ou inexistant.");
    }

    // 2. Vérification indépendante du mot de passe
    if (request.getMotDePasse() == null || request.getMotDePasse().trim().isEmpty()) {
        errors.put("motDePasse", "Le mot de passe est obligatoire.");
    } else if (partenaireOpt.isPresent()) {
        // Le partenaire existe, on vérifie si son mot de passe correspond
        Partenaire partenaire = partenaireOpt.get();
        boolean passwordMatches = org.apache.commons.codec.digest.DigestUtils.sha256Hex(request.getMotDePasse()).equals(partenaire.getMotDePasse());
        
        if (!passwordMatches) {
            errors.put("motDePasse", "Mot de passe incorrect.");
        }
    } else {
        // Si l'email est faux, on met aussi une erreur sur le mot de passe pour forcer l'affichage des deux simultanément
        errors.put("motDePasse", "Mot de passe incorrect.");
    }

    // S'il y a la moindre erreur, on renvoie la map complète avec un code 400 (Bad Request)
    if (!errors.isEmpty()) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    // Succès de la connexion
    Partenaire partenaire = partenaireOpt.get();
    String token = UUID.randomUUID().toString();
    sessionService.put(token, "PARTENAIRE:" + partenaire.getIdPartenaire());

    return ResponseEntity.ok(new PartenaireLoginResponse(token, PartenaireMapper.toDTO(partenaire)));
}

    @PostMapping("/utilisateur/login")
    public ResponseEntity<?> loginUtilisateur(@Valid @RequestBody LoginRequest request) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(request.getEmail());

        if (utilisateur.isEmpty()
                || !DigestUtils.sha256Hex(request.getMotDePasse()).equals(utilisateur.get().getMotDePasse())) {
            return unauthorized();
        }

        String token = UUID.randomUUID().toString();
        sessionService.put(token, "UTILISATEUR:" + utilisateur.get().getIdUtilisateur());

        return ResponseEntity.ok(new UtilisateurLoginResponse(token, UtilisateurMapper.toDTO(utilisateur.get())));
    }

    @PostMapping("/utilisateur/register")
    public ResponseEntity<?> registerUtilisateur(@Valid @RequestBody RegisterRequest request) {

        if (!request.motDePasse().equals(request.confirmMotDePasse())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Les mots de passe ne correspondent pas"));
        }

        Map<String, String> errors = new HashMap<>();

        if (utilisateurRepository.findByEmail(request.email()).isPresent()) {
            errors.put("email", "Un compte existe déjà avec cet email");
        }

        if (utilisateurRepository.findByTelephone(request.telephone()).isPresent()) {
            errors.put("telephone", "Un compte existe déjà avec ce numéro de téléphone");
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }

        CodeReference genre = codeReferenceRepository.findByRefDomaineAndRefAbrev("GENRE", request.sexe())
                .orElseThrow(() -> new IllegalStateException("Référence de genre introuvable : " + request.sexe()));

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(request.nom());
        utilisateur.setPrenom(request.prenom());
        utilisateur.setEmail(request.email());
        utilisateur.setTelephone(request.telephone());
        utilisateur.setDateNaissance(request.dateNaissance());
        utilisateur.setGenre(genre);
        utilisateur.setMotDePasse(DigestUtils.sha256Hex(request.motDePasse()));

        Utilisateur saved = utilisateurRepository.save(utilisateur); // ✏️ on garde la référence "saved"

        emailBienvenuMembreService.envoyerBienvenueMembre(saved); // ➕ envoi de l'email de bienvenue

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Compte créé avec succès"));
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

    @PostMapping("/utilisateur/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        passwordResetService.demanderReinitialisation(request.email());
        return ResponseEntity.ok(Map.of("message", "Un code de vérification a été envoyé à votre email."));
    }

    @PostMapping("/utilisateur/verify-code")
    public ResponseEntity<?> verifyCode(@RequestBody VerifyCodeRequest request) {
        passwordResetService.verifierCode(request.email(), request.code());
        return ResponseEntity.ok(Map.of("message", "Code valide."));
    }

    @PostMapping("/utilisateur/resend-code")
    public ResponseEntity<?> resendCode(@RequestBody ResendCodeRequest request) {
        passwordResetService.renvoyerCode(request.email());
        return ResponseEntity.ok(Map.of("message", "Un nouveau code a été envoyé."));
    }

    @PostMapping("/utilisateur/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        passwordResetService.reinitialiserMotDePasse(request);
        return ResponseEntity.ok(Map.of("message", "Mot de passe réinitialisé avec succès."));
    }

}