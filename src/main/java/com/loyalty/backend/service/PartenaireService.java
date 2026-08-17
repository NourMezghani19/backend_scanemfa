package com.loyalty.backend.service;

import com.loyalty.backend.repository.SecteurModeDefautRepository;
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

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.PartenaireCreateDTO;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.dto.PartenaireUpdateDTO;
import com.loyalty.backend.dto.SecteurDTO;
import com.loyalty.backend.exception.FieldValidationException;
import com.loyalty.backend.exception.PartenaireValidator;
import com.loyalty.backend.mapper.PartenaireMapper;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.AdministrateurRepository;
import com.loyalty.backend.repository.CodeReferenceRepository;
import com.loyalty.backend.repository.PartenaireRepository;
import com.loyalty.backend.repository.UtilisateurRepository;
import com.loyalty.backend.util.PasswordGenerator;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartenaireService {

    // ⚠️ Adaptez ces deux valeurs aux vrais ref_domaine utilisés dans votre table code_reference.
    // Vérifiez avec : SELECT DISTINCT ref_domaine FROM code_reference;
    private static final String SECTEUR_DOMAINE = "SECTEUR_ACTIVITE";
    private static final String MODE_DOMAINE = "MODE_PARTENAIRE";

    private final SecteurModeDefautRepository secteurModeDefautRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    private final PartenaireRepository partenaireRepository;
    private final AdministrateurRepository administrateurRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CodeReferenceRepository codeReferenceRepository;
    private final EmailService emailService;

    private String normalizePhoneNumber(String phone) {
        if (phone == null) {
            return null;
        }
        String cleaned = phone.replaceAll("[\\s\\-\\(\\)]", "");
        if (cleaned.startsWith("+216")) {
            return cleaned.substring(4);
        }
        if (cleaned.startsWith("216") && cleaned.length() == 11) {
            return cleaned.substring(3);
        }
        return cleaned;
    }

    /**
     * Résout le secteur choisi et détermine le mode effectif :
     * - si idMode est fourni par le front, on l'utilise ;
     * - sinon on retombe sur le mode par défaut du secteur (secteur_mode_defaut) ;
     * - si aucun des deux n'existe, le secteur n'a pas de mode par défaut : erreur de validation.
     */
    private CodeReference[] resolveSecteurEtMode(Integer idSecteurActivite, Integer idMode) {
        CodeReference secteur = codeReferenceRepository.findById(idSecteurActivite)
                .orElseThrow(() -> new EntityNotFoundException("Secteur d'activité introuvable : " + idSecteurActivite));

        CodeReference mode;
        if (idMode != null) {
            mode = codeReferenceRepository.findById(idMode)
                    .orElseThrow(() -> new EntityNotFoundException("Mode introuvable : " + idMode));
        } else {
            mode = secteurModeDefautRepository.findById(idSecteurActivite)
                    .map(smd -> smd.getModeDefaut())
                    .orElseThrow(() -> {
                        Map<String, String> errors = new HashMap<>();
                        errors.put("mode", "Ce secteur n'a pas de mode par défaut : veuillez en choisir un manuellement.");
                        return new FieldValidationException(errors);
                    });
        }

        return new CodeReference[] { secteur, mode };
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

    /**
     * Liste fermée des domaines (secteurs d'activité) pour les listes déroulantes du front,
     * chacun accompagné de son mode par défaut s'il en a un.
     */
    public List<SecteurDTO> findAllSecteurs() {
        return codeReferenceRepository.findByRefDomaine(SECTEUR_DOMAINE)
                .stream()
                .map(secteur -> new SecteurDTO(
                        secteur.getIdRef(),
                        secteur.getRefAbrev(),
                        secteur.getRefValeur(),
                        secteurModeDefautRepository.findById(secteur.getIdRef())
                                .map(smd -> toCodeRefDTO(smd.getModeDefaut()))
                                .orElse(null)
                ))
                .toList();
    }

    /**
     * Les 5 modes disponibles (Accès continu, Billet unique, Carnet/crédits, Horodaté, Abonnement).
     */
    public List<CodeReferenceDTO> findAllModes() {
        return codeReferenceRepository.findByRefDomaine(MODE_DOMAINE)
                .stream()
                .map(this::toCodeRefDTO)
                .toList();
    }

    private CodeReferenceDTO toCodeRefDTO(CodeReference ref) {
        if (ref == null) return null;
        return new CodeReferenceDTO(ref.getIdRef(), ref.getRefDomaine(), ref.getRefAbrev(), ref.getRefValeur());
    }

    public PartenaireDTO update(Integer id, PartenaireUpdateDTO dto, MultipartFile logo) {

        String numTelNettoye = normalizePhoneNumber(dto.numTelephone());

        PartenaireValidator.validateProfil(
                dto.nomEtablissement(),
                dto.idSecteurActivite(),
                dto.adresse(),
                dto.emailContact(),
                numTelNettoye
        );

        Map<String, String> errors = new HashMap<>();

        if (partenaireRepository.existsByEmailContactAndIdPartenaireNot(dto.emailContact(), id)
                || administrateurRepository.existsByEmail(dto.emailContact())
                || utilisateurRepository.existsByEmail(dto.emailContact())) {
            errors.put("emailContact", "Cet e-mail est déjà utilisé dans le système.");
        }

        if (partenaireRepository.existsByNomEtablissementAndIdPartenaireNot(dto.nomEtablissement(), id)) {
            errors.put("nomEtablissement", "Ce nom d'établissement est déjà utilisé.");
        }

        if (partenaireRepository.existsByNumTelephoneAndIdPartenaireNot(numTelNettoye, id)
                || utilisateurRepository.existsByTelephone(numTelNettoye)) {
            errors.put("numTelephone", "Ce numéro de téléphone est déjà utilisé dans le système.");
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }

        Partenaire partenaire = partenaireRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + id));

        CodeReference[] secteurEtMode = resolveSecteurEtMode(dto.idSecteurActivite(), dto.idMode());

        partenaire.setNomEtablissement(dto.nomEtablissement());
        partenaire.setSecteurActivite(secteurEtMode[0]);
        partenaire.setMode(secteurEtMode[1]);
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

        String numTelNettoye = normalizePhoneNumber(request.numTelephone());

        Map<String, String> errors = new HashMap<>();

        if (partenaireRepository.existsByEmailContact(request.emailContact())
                || administrateurRepository.existsByEmail(request.emailContact())
                || utilisateurRepository.existsByEmail(request.emailContact())) {
            errors.put("emailContact", "Cet e-mail est déjà utilisé dans le système.");
        }

        if (partenaireRepository.existsByNomEtablissement(request.nomEtablissement())) {
            errors.put("nomEtablissement", "Ce nom d'établissement existe déjà.");
        }

        if (partenaireRepository.existsByNumTelephoneAndIdPartenaireNot(numTelNettoye, null)
                || utilisateurRepository.existsByTelephone(numTelNettoye)) {
            errors.put("numTelephone", "Ce numéro de téléphone est déjà utilisé dans le système.");
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }

        CodeReference[] secteurEtMode = resolveSecteurEtMode(request.idSecteurActivite(), request.idMode());

        String motDePasseGenere = PasswordGenerator.generate(10);
        Partenaire partenaire = new Partenaire();
        partenaire.setNomEtablissement(request.nomEtablissement());
        partenaire.setSecteurActivite(secteurEtMode[0]);
        partenaire.setMode(secteurEtMode[1]);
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