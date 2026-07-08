package com.loyalty.backend.service;

import com.loyalty.backend.dto.UtilisateurPartenaireDTO;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.repository.InscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UtilisateurPartenaireService {

    private final InscriptionRepository inscriptionRepository;

    public Page<UtilisateurPartenaireDTO> findByPartenaire(Integer idPartenaire, String search, Pageable pageable) {
        Page<Inscription> inscriptions = inscriptionRepository.searchByPartenaire(idPartenaire, search, pageable);

        return inscriptions.map(i -> new UtilisateurPartenaireDTO(
            i.getUtilisateur().getIdUtilisateur(),
            i.getUtilisateur().getNom(),
            i.getUtilisateur().getPrenom(),
            i.getUtilisateur().getEmail(),
            i.getUtilisateur().getTelephone(),
            i.getDateInscription(),
            i.getStatutInscription() != null &&
                "ACTIF".equalsIgnoreCase(i.getStatutInscription().getRefAbrev())
        ));
    }
}