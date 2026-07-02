package com.loyalty.backend.service;

import com.loyalty.backend.dto.AdministrateurDTO;
import com.loyalty.backend.mapper.AdministrateurMapper;
import com.loyalty.backend.model.Administrateur;
import com.loyalty.backend.repository.AdministrateurRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdministrateurService {

    private final AdministrateurRepository administrateurRepository;

    public List<AdministrateurDTO> findAll() {
        return administrateurRepository.findAll()
                .stream()
                .map(AdministrateurMapper::toDTO)
                .toList();
    }

    public AdministrateurDTO findById(Integer id) {
        Administrateur administrateur = administrateurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Administrateur introuvable : " + id));
        return AdministrateurMapper.toDTO(administrateur);
    }
}