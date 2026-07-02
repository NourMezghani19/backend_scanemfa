// service/PartenaireService.java
package com.loyalty.backend.service;

import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.PartenaireRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PartenaireService {

    private final PartenaireRepository partenaireRepository;

    public List<Partenaire> findAll() {
        return partenaireRepository.findAll();
    }

    public Partenaire findById(Integer id) {
        return partenaireRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + id));
    }
}