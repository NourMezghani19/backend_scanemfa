package com.loyalty.backend.service;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import com.loyalty.backend.dto.PartenaireCreateDTO;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.mapper.PartenaireMapper;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.PartenaireRepository;
import com.loyalty.backend.util.PasswordGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class PartenaireService {

    private final PartenaireRepository partenaireRepository;
    private final EmailService emailService;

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

    public PartenaireDTO create(PartenaireCreateDTO request) {
        if (partenaireRepository.existsByEmailContact(request.emailContact())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cet e-mail existe déjà.");
        }

        if (partenaireRepository.existsByNomEtablissement(request.nomEtablissement())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ce nom d'établissement existe déjà.");
        }

        String motDePasseGenere = PasswordGenerator.generate(10);
        Partenaire partenaire = new Partenaire();
        partenaire.setNomEtablissement(request.nomEtablissement());
        partenaire.setSecteurActivite(request.secteurActivite());
        partenaire.setAdresse(request.adresse());
        partenaire.setEmailContact(request.emailContact());
        partenaire.setNumTelephone(request.numTelephone());
        partenaire.setLogo(request.logo());
        partenaire.setMotDePasse(DigestUtils.sha256Hex(motDePasseGenere));
        partenaire.setDateCreation(LocalDateTime.now());
        Partenaire saved = partenaireRepository.save(partenaire);
        emailService.envoyerIdentifiantsPartenaire(
                saved.getEmailContact(), saved.getNomEtablissement(), motDePasseGenere);
        return PartenaireMapper.toDTO(saved);
    }

    public PartenaireDTO update(Integer id, PartenaireCreateDTO request) {
        Partenaire partenaire = partenaireRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + id));

        if (!partenaire.getEmailContact().equals(request.emailContact())
                && partenaireRepository.existsByEmailContact(request.emailContact())) {
            throw new IllegalArgumentException(
                    "Un partenaire utilise déjà cet email : " + request.emailContact());
        }

        partenaire.setNomEtablissement(request.nomEtablissement());
        partenaire.setSecteurActivite(request.secteurActivite());
        partenaire.setAdresse(request.adresse());
        partenaire.setEmailContact(request.emailContact());
        partenaire.setNumTelephone(request.numTelephone());
        partenaire.setLogo(request.logo());

        return PartenaireMapper.toDTO(partenaireRepository.save(partenaire));
    }

    public void delete(Integer id) {
        if (!partenaireRepository.existsById(id)) {
            throw new EntityNotFoundException("Partenaire introuvable : " + id);
        }
        partenaireRepository.deleteById(id);
    }
}