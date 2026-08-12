package com.loyalty.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.loyalty.backend.dto.PartenaireCreateDTO;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.dto.PartenaireUpdateDTO;
import com.loyalty.backend.exception.FieldValidationException;
import com.loyalty.backend.exception.PartenaireValidator;
import com.loyalty.backend.mapper.PartenaireMapper;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.AdministrateurRepository;
import com.loyalty.backend.repository.PartenaireRepository;
import com.loyalty.backend.repository.UtilisateurRepository;
import com.loyalty.backend.util.PasswordGenerator;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartenaireService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private final PartenaireRepository partenaireRepository;
    private final AdministrateurRepository administrateurRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EmailService emailService;

    /**
     * Méthode utilitaire pour nettoyer et normaliser les numéros de téléphone tunisiens.
     * Enlève +216, 216 au début, ainsi que les espaces et caractères spéciaux.
     */
    private String normalizePhoneNumber(String phone) {
        if (phone == null) {
            return null;
        }
        // Supprime les espaces, tirets et parenthèses
        String cleaned = phone.replaceAll("[\\s\\-\\(\\)]", "");

        // Retire le préfixe +216
        if (cleaned.startsWith("+216")) {
            return cleaned.substring(4);
        }
        // Retire le préfixe 216 si le numéro fait 11 chiffres
        if (cleaned.startsWith("216") && cleaned.length() == 11) {
            return cleaned.substring(3);
        }

        return cleaned;
    }

    public List<PartenaireDTO> findAll() {
        return partenaireRepository.findAll()
                .stream()
                .map(PartenaireMapper::toDTO)
                .toList();
    }

    public PartenaireDTO findById(Integer id) {
        Partenaire partenaire = partenaireRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + id));
        return PartenaireMapper.toDTO(partenaire);
    }

    public PartenaireDTO update(Integer id, PartenaireUpdateDTO dto, MultipartFile logo) {

        // 1. Normalisation du numéro de téléphone
        String numTelNettoye = normalizePhoneNumber(dto.numTelephone());

        PartenaireValidator.validateProfil(
                dto.nomEtablissement(),
                dto.secteurActivite(),
                dto.adresse(),
                dto.emailContact(),
                numTelNettoye
        );

        Map<String, String> errors = new HashMap<>();

        // Check Email (Partenaire, Admin, Utilisateur)
        if (partenaireRepository.existsByEmailContactAndIdPartenaireNot(dto.emailContact(), id)
                || administrateurRepository.existsByEmail(dto.emailContact())
                || utilisateurRepository.existsByEmail(dto.emailContact())) {
            errors.put("emailContact", "Cet e-mail est déjà utilisé dans le système.");
        }

        // Check Nom Établissement
        if (partenaireRepository.existsByNomEtablissementAndIdPartenaireNot(dto.nomEtablissement(), id)) {
            errors.put("nomEtablissement", "Ce nom d'établissement est déjà utilisé.");
        }

        // Check Téléphone avec le numéro normalisé (Partenaire et Utilisateur)
        if (partenaireRepository.existsByNumTelephoneAndIdPartenaireNot(numTelNettoye, id)
                || utilisateurRepository.existsByTelephone(numTelNettoye)) {
            errors.put("numTelephone", "Ce numéro de téléphone est déjà utilisé dans le système.");
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }

        Partenaire partenaire = partenaireRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + id));

        if (partenaireRepository.existsByNomEtablissementAndIdPartenaireNot(dto.nomEtablissement(), id)) {
            Map<String, String> errors = new java.util.HashMap<>();
            errors.put("nomEtablissement", "Ce nom d'établissement existe déjà.");
            throw new com.loyalty.backend.exception.FieldValidationException(errors);
        }

        partenaire.setNomEtablissement(dto.nomEtablissement());
        partenaire.setSecteurActivite(dto.secteurActivite());
        partenaire.setAdresse(dto.adresse());
        partenaire.setEmailContact(dto.emailContact());
        partenaire.setNumTelephone(numTelNettoye);

        if (logo != null && !logo.isEmpty()) {
            try {
                if (partenaire.getLogo() != null) {
                    String oldFilename = partenaire.getLogo().replace("/uploads/", "");
                    Path oldPath = Paths.get(uploadDir + oldFilename);
                    Files.deleteIfExists(oldPath);
                }

                String extension = "";
                String originalName = logo.getOriginalFilename();
                if (originalName != null && originalName.contains(".")) {
                    extension = originalName.substring(originalName.lastIndexOf("."));
                }
                String filename = UUID.randomUUID() + extension;

                Path path = Paths.get(uploadDir + filename);
                Files.createDirectories(path.getParent());
                Files.write(path, logo.getBytes());
                partenaire.setLogo("/uploads/" + filename);

            } catch (IOException e) {
                throw new RuntimeException("Erreur lors de l'enregistrement du logo", e);
            }
        }

        Partenaire saved = partenaireRepository.save(partenaire);
        return PartenaireMapper.toDTO(saved);
    }

    public void changerMotDePasse(Integer id, String ancien, String nouveau) {

        PartenaireValidator.validateMotDePasse(ancien, nouveau, null);

        Partenaire p = partenaireRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + id));

        if (!DigestUtils.sha256Hex(ancien).equals(p.getMotDePasse())) {
            throw new BadCredentialsException("Ancien mot de passe incorrect");
        }

        p.setMotDePasse(DigestUtils.sha256Hex(nouveau));
        partenaireRepository.save(p);

        emailService.envoyerConfirmationChangementMotDePasse(p.getEmailContact(), p.getNomEtablissement());
    }

    public PartenaireDTO create(PartenaireCreateDTO request, MultipartFile logo) {

        // 1. Normalisation du numéro de téléphone
        String numTelNettoye = normalizePhoneNumber(request.numTelephone());

        Map<String, String> errors = new HashMap<>();

        // Check Email
        if (partenaireRepository.existsByEmailContact(request.emailContact())
                || administrateurRepository.existsByEmail(request.emailContact())
                || utilisateurRepository.existsByEmail(request.emailContact())) {
            errors.put("emailContact", "Cet e-mail est déjà utilisé dans le système.");
        }

        // Check Nom Établissement
        if (partenaireRepository.existsByNomEtablissement(request.nomEtablissement())) {
            errors.put("nomEtablissement", "Ce nom d'établissement existe déjà.");
        }

        // Check Téléphone avec le numéro normalisé
        if (partenaireRepository.existsByNumTelephoneAndIdPartenaireNot(numTelNettoye, null )
                || utilisateurRepository.existsByTelephone(numTelNettoye)) {
            errors.put("numTelephone", "Ce numéro de téléphone est déjà utilisé dans le système.");
        }
        
        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }

        String motDePasseGenere = PasswordGenerator.generate(10);
        Partenaire partenaire = new Partenaire();
        partenaire.setNomEtablissement(request.nomEtablissement());
        partenaire.setSecteurActivite(request.secteurActivite());
        partenaire.setAdresse(request.adresse());
        partenaire.setEmailContact(request.emailContact());
        partenaire.setNumTelephone(numTelNettoye);
        partenaire.setMotDePasse(DigestUtils.sha256Hex(motDePasseGenere));
        partenaire.setDateCreation(LocalDateTime.now());

        if (logo != null && !logo.isEmpty()) {
            try {
                String extension = "";
                String originalName = logo.getOriginalFilename();
                if (originalName != null && originalName.contains(".")) {
                    extension = originalName.substring(originalName.lastIndexOf("."));
                }
                String filename = UUID.randomUUID() + extension;

                Path path = Paths.get(uploadDir + filename);
                Files.createDirectories(path.getParent());
                Files.write(path, logo.getBytes());

                partenaire.setLogo("/uploads/" + filename);
            } catch (IOException e) {
                throw new RuntimeException("Erreur lors de l'enregistrement du logo", e);
            }
        }
        Partenaire saved = partenaireRepository.save(partenaire);
        emailService.envoyerIdentifiantsPartenaire(
                saved.getEmailContact(), saved.getNomEtablissement(), motDePasseGenere);
        return PartenaireMapper.toDTO(saved);
    }

    public void delete(Integer id) {
        if (!partenaireRepository.existsById(id)) {
            throw new EntityNotFoundException("Partenaire introuvable : " + id);
        }
        partenaireRepository.deleteById(id);
    }
}