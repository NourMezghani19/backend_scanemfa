package com.loyalty.backend.service;

import com.loyalty.backend.dto.ResetPasswordRequest;
import com.loyalty.backend.model.CodeReinitialisation;
import com.loyalty.backend.model.Utilisateur;
import com.loyalty.backend.repository.CodeReinitialisationRepository;
import com.loyalty.backend.repository.UtilisateurRepository;
import com.loyalty.backend.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final int EXPIRATION_MINUTES = 3;
    private static final int RESEND_COOLDOWN_SECONDS = 60;

    private final UtilisateurRepository utilisateurRepository;
    private final CodeReinitialisationRepository codeReinitialisationRepository;
    private final EmailResetPasswordService emailResetPasswordService;

    public void demanderReinitialisation(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun compte associé à cet email."));

        genererEtEnvoyerCode(utilisateur.getEmail());
    }

    public void renvoyerCode(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun compte associé à cet email."));

        codeReinitialisationRepository.findTopByEmailAndUtiliseFalseOrderByDateCreationDesc(email)
                .ifPresent(dernierCode -> {
                    long secondesEcoulees = ChronoUnit.SECONDS.between(dernierCode.getDateCreation(), LocalDateTime.now());
                    if (secondesEcoulees < RESEND_COOLDOWN_SECONDS) {
                        throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                                "Veuillez patienter avant de redemander un code.");
                    }
                });

        genererEtEnvoyerCode(utilisateur.getEmail());
    }

    public void verifierCode(String email, String code) {
        recupererCodeValide(email, code);
    }

    public void reinitialiserMotDePasse(ResetPasswordRequest request) {
        if (!request.nouveauMotDePasse().equals(request.confirmMotDePasse())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les mots de passe ne correspondent pas.");
        }

        CodeReinitialisation codeValide = recupererCodeValide(request.email(), request.code());

        Utilisateur utilisateur = utilisateurRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun compte associé à cet email."));

        utilisateur.setMotDePasse(DigestUtils.sha256Hex(request.nouveauMotDePasse()));
        utilisateurRepository.save(utilisateur);

        codeValide.setUtilise(true);
        codeReinitialisationRepository.save(codeValide);
    }

    private void genererEtEnvoyerCode(String email) {
        // invalider les anciens codes non utilisés
        codeReinitialisationRepository.findTopByEmailAndUtiliseFalseOrderByDateCreationDesc(email)
                .ifPresent(ancien -> {
                    ancien.setUtilise(true);
                    codeReinitialisationRepository.save(ancien);
                });

        String code = CodeGenerator.generate();
        LocalDateTime maintenant = LocalDateTime.now();

        CodeReinitialisation nouveauCode = new CodeReinitialisation();
        nouveauCode.setEmail(email);
        nouveauCode.setCode(code);
        nouveauCode.setDateCreation(maintenant);
        nouveauCode.setDateExpiration(maintenant.plusMinutes(EXPIRATION_MINUTES));
        nouveauCode.setUtilise(false);
        codeReinitialisationRepository.save(nouveauCode);

        emailResetPasswordService.envoyerCodeReinitialisation(email, code);
    }

    private CodeReinitialisation recupererCodeValide(String email, String code) {
        CodeReinitialisation codeReinitialisation = codeReinitialisationRepository
                .findTopByEmailAndUtiliseFalseOrderByDateCreationDesc(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucun code actif pour cet email."));

        if (!codeReinitialisation.getCode().equals(code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code incorrect.");
        }

        if (LocalDateTime.now().isAfter(codeReinitialisation.getDateExpiration())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le code a expiré.");
        }

        return codeReinitialisation;
    }
}