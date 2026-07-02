// service/TypeAbonnementService.java
package com.loyalty.backend.service;

import com.loyalty.backend.model.TypeAbonnement;
import com.loyalty.backend.repository.TypeAbonnementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeAbonnementService {

    private final TypeAbonnementRepository typeAbonnementRepository;

    public List<TypeAbonnement> findAll() {
        return typeAbonnementRepository.findAll();
    }

    public TypeAbonnement findById(Integer id) {
        return typeAbonnementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Type d'abonnement introuvable : " + id));
    }

    // lister(idP) du diagramme UML
    public List<TypeAbonnement> findByPartenaire(Integer idPartenaire) {
        return typeAbonnementRepository.findByPartenaireIdPartenaire(idPartenaire);
    }
}