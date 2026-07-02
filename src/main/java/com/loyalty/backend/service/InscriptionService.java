package com.loyalty.backend.service;

import com.loyalty.backend.dto.InscriptionDTO;
import com.loyalty.backend.mapper.InscriptionMapper;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.repository.InscriptionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;

    public List<InscriptionDTO> findAll() {
        return inscriptionRepository.findAll()
                .stream()
                .map(InscriptionMapper::toDTO)
                .toList();
    }

    public InscriptionDTO findById(Integer id) {
        Inscription inscription = inscriptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable : " + id));
        return InscriptionMapper.toDTO(inscription);
    }

    public List<InscriptionDTO> findByPartenaire(Integer idPartenaire) {
        return inscriptionRepository.findByPartenaireIdPartenaire(idPartenaire)
                .stream()
                .map(InscriptionMapper::toDTO)
                .toList();
    }

    public List<InscriptionDTO> findByUtilisateur(Integer idUtilisateur) {
        return inscriptionRepository.findByUtilisateurIdUtilisateur(idUtilisateur)
                .stream()
                .map(InscriptionMapper::toDTO)
                .toList();
    }
}