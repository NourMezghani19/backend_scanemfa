package com.loyalty.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.dto.PartenaireUpdateDTO;
import com.loyalty.backend.exception.PartenaireValidator;
import com.loyalty.backend.mapper.PartenaireMapper;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.PartenaireRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartenaireService {

    private static final String UPLOAD_DIR = "uploads/";

    private final PartenaireRepository partenaireRepository;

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

        // ---- Validation des champs (remplace la validation front du .jsx) ----
        PartenaireValidator.validateProfil(
                dto.nomEtablissement(),
                dto.secteurActivite(),
                dto.adresse(),
                dto.emailContact(),
                dto.numTelephone()
        );

        Partenaire partenaire = partenaireRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + id));

        partenaire.setNomEtablissement(dto.nomEtablissement());
        partenaire.setSecteurActivite(dto.secteurActivite());
        partenaire.setAdresse(dto.adresse());
        partenaire.setEmailContact(dto.emailContact());
        partenaire.setNumTelephone(dto.numTelephone());

        if (logo != null && !logo.isEmpty()) {
            try {
                if (partenaire.getLogo() != null) {
                    String oldFilename = partenaire.getLogo().replace("/uploads/", "");
                    Path oldPath = Paths.get(UPLOAD_DIR + oldFilename);
                    Files.deleteIfExists(oldPath);
                }

                String extension = "";
                String originalName = logo.getOriginalFilename();
                if (originalName != null && originalName.contains(".")) {
                    extension = originalName.substring(originalName.lastIndexOf("."));
                }
                String filename = UUID.randomUUID() + extension;

                Path path = Paths.get(UPLOAD_DIR + filename);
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

        // ---- Validation du mot de passe (remplace PASS_REGEX du .jsx) ----
        PartenaireValidator.validateMotDePasse(ancien, nouveau, null);

        Partenaire p = partenaireRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + id));

        if (!DigestUtils.sha256Hex(ancien).equals(p.getMotDePasse())) {
            throw new BadCredentialsException("Ancien mot de passe incorrect");
        }

        p.setMotDePasse(DigestUtils.sha256Hex(nouveau));
        partenaireRepository.save(p);
    }
}