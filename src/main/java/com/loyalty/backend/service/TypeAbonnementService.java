package com.loyalty.backend.service;

import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.mapper.TypeAbonnementMapper;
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

    public List<TypeAbonnementDTO> findAll() {
        return typeAbonnementRepository.findAll()
                .stream()
                .map(TypeAbonnementMapper::toDTO)
                .toList();
    }

    public TypeAbonnementDTO findById(Integer id) {
        TypeAbonnement typeAbonnement = typeAbonnementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Type d'abonnement introuvable : " + id));
        return TypeAbonnementMapper.toDTO(typeAbonnement);
    }

    public List<TypeAbonnementDTO> findByPartenaire(Integer idPartenaire) {
        return typeAbonnementRepository.findByPartenaireIdPartenaire(idPartenaire)
                .stream()
                .map(TypeAbonnementMapper::toDTO)
                .toList();
    }
}