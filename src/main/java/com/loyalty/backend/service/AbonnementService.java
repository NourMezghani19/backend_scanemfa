package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.mapper.AbonnementMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbonnementService {
    private static final String STATUT_DOMAINE = "STATUT_ABONNEMENT";

    private final AbonnementRepository abonnementRepository;
    private final PartenaireRepository partenaireRepository;
    private final TypeAbonnementRepository typeAbonnementRepository;
    private final CodeReferenceRepository codeReferenceRepository;
    private final InscriptionRepository inscriptionRepository;
    public List<AbonnementDTO> findAll() {
        return abonnementRepository.findAll()
                .stream()
                .map(AbonnementMapper::toDTO)
                .toList();
    }

    public AbonnementDTO findById(Integer id) {
        return AbonnementMapper.toDTO(findEntityById(id));
    }
    public List<AbonnementDTO> findByUtilisateur(Integer idUtilisateur) {
    List<Integer> idsPartenaire = inscriptionRepository
            .findByUtilisateurIdUtilisateur(idUtilisateur)
            .stream()
            .filter(inscription -> {
                var statut = inscription.getStatutInscription();
                if (statut == null) return false;
                String valeur = statut.getRefValeur() != null ? statut.getRefValeur().toLowerCase() : "";
                String abrev = statut.getRefAbrev() != null ? statut.getRefAbrev().toLowerCase() : "";
                return valeur.equals("actif") || abrev.equals("a");
            })
            .map(inscription -> inscription.getPartenaire().getIdPartenaire())
            .distinct()
            .toList();

    if (idsPartenaire.isEmpty()) {
        return List.of();
    }
     return abonnementRepository.findByPartenaireIdPartenaireIn(idsPartenaire)
            .stream()
            .map(AbonnementMapper::toDTO)
            .toList();
}

    public List<AbonnementDTO> findByPartenaire(Integer idPartenaire) {
        return abonnementRepository.findByPartenaireIdPartenaireAndDateFinAfter(idPartenaire, LocalDate.now())
                .stream()
                .map(AbonnementMapper::toDTO)
                .toList();
    }

    public boolean verifierValidite(Integer id) {
        Abonnement a = findEntityById(id);
        return !a.getDateFin().isBefore(LocalDate.now());
    }

    public long getJoursRestants(Integer id) {
        Abonnement a = findEntityById(id);
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), a.getDateFin());
    }

    public AbonnementDTO save(AbonnementDTO dto) {
        Abonnement a = new Abonnement();

    a.setPartenaire(partenaireRepository.findById(dto.partenaire().idPartenaire())
            .orElseThrow(() -> new EntityNotFoundException("Partenaire non trouvé")));
    var type = typeAbonnementRepository.findById(dto.typeAbonnement().idTypeAbonnement())
            .orElseThrow(() -> new EntityNotFoundException("Type abonnement non trouvé"));
    a.setTypeAbonnement(type);

    AbonnementValidator.validate(dto, type); // <-- validation ici

    a.setDateDebut(dto.dateDebut());
    a.setDateFin(dto.dateFin());
    a.setPrix(dto.prix());
    a.setDescription(dto.description());

    a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, "ACTIF")
            .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF non trouvé dans le domaine " + STATUT_DOMAINE)));

    return AbonnementMapper.toDTO(abonnementRepository.save(a));}

    // Modification d'un abonnement existant (type, dates, prix, description)
    public AbonnementDTO update(Integer id, AbonnementDTO dto) {
        Abonnement a = findEntityById(id);
    var type = a.getTypeAbonnement();

    if (dto.typeAbonnement() != null && dto.typeAbonnement().idTypeAbonnement() != null) {
        type = typeAbonnementRepository.findById(dto.typeAbonnement().idTypeAbonnement())
                .orElseThrow(() -> new EntityNotFoundException("Type abonnement non trouvé"));
        a.setTypeAbonnement(type);
    }

    AbonnementValidator.validate(dto, type); // <-- validation ici aussi

    a.setDateDebut(dto.dateDebut());
    a.setDateFin(dto.dateFin());
    a.setPrix(dto.prix());
    a.setDescription(dto.description());

    return AbonnementMapper.toDTO(abonnementRepository.save(a));}

    // Bascule Activer / Désactiver (ou tout autre code du domaine STATUT_ABONNEMENT)
    public AbonnementDTO changerStatut(Integer id, String refAbrev) {
        Abonnement a = findEntityById(id);
        a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, refAbrev)
                .orElseThrow(() -> new EntityNotFoundException("Statut '" + refAbrev + "' non trouvé dans le domaine " + STATUT_DOMAINE)));
        return AbonnementMapper.toDTO(abonnementRepository.save(a));
    }

    // Suppression d'un abonnement
    public void delete(Integer id) {
        Abonnement a = findEntityById(id);
        abonnementRepository.delete(a);
    }

    private Abonnement findEntityById(Integer id) {
        return abonnementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abonnement introuvable : " + id));
    }
    
}