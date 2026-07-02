package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.mapper.AbonnementMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.repository.AbonnementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbonnementService {
    private static final String STATUT_ACTIF = "ACTIF";

    private final AbonnementRepository abonnementRepository;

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
        return abonnementRepository.findByUtilisateurIdUtilisateur(idUtilisateur)
                .stream()
                .map(AbonnementMapper::toDTO)
                .toList();
    }

    public List<AbonnementDTO> findAbonnementsActifs(Integer idPartenaire) {
        return abonnementRepository.findByPartenaireIdPartenaireAndStatutAbonnementRefAbrev(idPartenaire, STATUT_ACTIF)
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
        return LocalDate.now().until(a.getDateFin()).getDays();
    }

    private Abonnement findEntityById(Integer id) {
        return abonnementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abonnement introuvable : " + id));
    }
}