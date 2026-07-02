// service/AdministrateurService.java
package com.loyalty.backend.service;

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

    public List<Administrateur> findAll() {
        return administrateurRepository.findAll();
    }

    public Administrateur findById(Integer id) {
        return administrateurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Administrateur introuvable : " + id));
    }
}