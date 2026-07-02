// service/InscriptionService.java
package com.loyalty.backend.service;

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

    public List<Inscription> findAll() {
        return inscriptionRepository.findAll();
    }

    public Inscription findById(Integer id) {
        return inscriptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable : " + id));
    }

    // listerUtilisateur(idP) du diagramme UML
    public List<Inscription> findByPartenaire(Integer idPartenaire) {
        return inscriptionRepository.findByPartenaireIdPartenaire(idPartenaire);
    }

    // listerPartenaire(idU) du diagramme UML
    public List<Inscription> findByUtilisateur(Integer idUtilisateur) {
        return inscriptionRepository.findByUtilisateurIdUtilisateur(idUtilisateur);
    }
}