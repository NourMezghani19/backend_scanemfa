package com.loyalty.backend.service;

import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.PartenaireRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.apache.commons.codec.digest.DigestUtils;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class PartenaireMotDePasseService {

    private static final int DUREE_VALIDITE_MINUTES = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PartenaireRepository partenaireRepository;
    private final EmailResetPasswordService emailService;

    // Stockage en memoire uniquement (aucune colonne/table ajoutee).
    // Cle = email en minuscules, Valeur = code + date d'expiration.
    // Les entrees expirees restent en memoire jusqu'a la prochaine tentative
    // sur cet email (volume negligeable pour un flow "mot de passe oublie").
    private final ConcurrentHashMap<String, CodeEntry> codesEnAttente = new ConcurrentHashMap<>();

    private record CodeEntry(String code, LocalDateTime expiration) {}

    /**
     * Genere un code a 6 chiffres, le garde en memoire quelques minutes,
     * puis l'envoie par email. Ne leve pas d'exception si l'email n'existe
     * pas : on repond silencieusement pour ne pas divulguer l'existence
     * du compte.
     */
    public void genererEtEnvoyerCode(String email) {
        String emailNormalise = email.trim().toLowerCase();

        partenaireRepository.findByEmailContact(email).ifPresent(partenaire -> {
            String code = genererCode();
            codesEnAttente.put(
                    emailNormalise,
                    new CodeEntry(code, LocalDateTime.now().plusMinutes(DUREE_VALIDITE_MINUTES))
            );
            emailService.envoyerCodeReinitialisation(email, code);
        });
    }

    /**
     * Vérifie que le code est valide SANS le consommer.
     * Utilisé par le front pour débloquer l'affichage du formulaire
     * de nouveau mot de passe, avant la réinitialisation définitive.
     */
    public void verifierCode(String email, String code) {
        String emailNormalise = email.trim().toLowerCase();

        CodeEntry entry = codesEnAttente.get(emailNormalise);
        boolean codeValide = entry != null
                && entry.code().equals(code)
                && entry.expiration().isAfter(LocalDateTime.now());

        if (!codeValide) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code invalide ou expire.");
        }
    }

    /**
     * Revérifie le code (au cas où il aurait expiré entre-temps) et
     * applique le nouveau mot de passe. Le code est consommé ici :
     * il ne peut servir qu'une seule fois.
     */
    public void verifierCodeEtReinitialiser(String email, String code, String nouveauMotDePasse) {
        String emailNormalise = email.trim().toLowerCase();

        CodeEntry entry = codesEnAttente.get(emailNormalise);
        boolean codeValide = entry != null
                && entry.code().equals(code)
                && entry.expiration().isAfter(LocalDateTime.now());

        if (!codeValide) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code invalide ou expire.");
        }

        Partenaire partenaire = partenaireRepository.findByEmailContact(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code invalide ou expire."));

        partenaire.setMotDePasse(DigestUtils.sha256Hex(nouveauMotDePasse));
        partenaireRepository.save(partenaire);

        // Le code ne doit servir qu'une seule fois.
        codesEnAttente.remove(emailNormalise);
    }

    private String genererCode() {
        int code = 100000 + RANDOM.nextInt(900000); // 6 chiffres
        return String.valueOf(code);
    }
}