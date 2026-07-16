package com.loyalty.backend.service;

import com.loyalty.backend.dto.InscriptiondetailDTO;
import com.loyalty.backend.mapper.InscriptionMapper;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.repository.CodeReferenceRepository;
import com.loyalty.backend.repository.InscriptionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InscriptionService {

    private static final String STATUT_DOMAINE = "STATUT_INSCRIPTION";

    private final InscriptionRepository inscriptionRepository;
    private final CodeReferenceRepository codeReferenceRepository;

    public InscriptiondetailDTO findById(Integer id) {
        return InscriptionMapper.toDTO(findEntityById(id));
    }

    public InscriptiondetailDTO toggleStatutMembre(Integer id) {
        Inscription i = findEntityById(id);
        boolean estActif = i.getStatutInscription() != null
                && "ACTIF".equals(i.getStatutInscription().getRefAbrev());
        String nouveauStatut = estActif ? "INACTIF" : "ACTIF";

        i.setStatutInscription(codeReferenceRepository
                .findByRefDomaineAndRefAbrev(STATUT_DOMAINE, nouveauStatut)
                .orElseThrow(() -> new EntityNotFoundException("Statut '" + nouveauStatut + "' non trouvé")));

        return InscriptionMapper.toDTO(inscriptionRepository.save(i));
    }

    public InscriptiondetailDTO retirerAbonnement(Integer id) {
        Inscription i = findEntityById(id);
        i.setAbonnement(null);
        return InscriptionMapper.toDTO(inscriptionRepository.save(i));
    }

    private Inscription findEntityById(Integer id) {
        return inscriptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable : " + id));
    }
}