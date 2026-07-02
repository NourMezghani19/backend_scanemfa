package com.loyalty.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.mapper.PartenaireMapper;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.PartenaireRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartenaireService {

    private final PartenaireRepository partenaireRepository;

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
}