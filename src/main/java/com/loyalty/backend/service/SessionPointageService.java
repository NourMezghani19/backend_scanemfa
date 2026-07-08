package com.loyalty.backend.service;

import com.loyalty.backend.dto.SessionPointageDTO;
import com.loyalty.backend.mapper.SessionPointageMapper;
import com.loyalty.backend.model.SessionPointage;
import com.loyalty.backend.repository.SessionPointageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionPointageService {

    private final SessionPointageRepository sessionPointageRepository;

    public List<SessionPointageDTO> findAll() {
        return sessionPointageRepository.findAll()
                .stream()
                .map(SessionPointageMapper::toDTO)
                .toList();
    }

    public SessionPointageDTO findById(Integer id) {
        SessionPointage session = sessionPointageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Session introuvable : " + id));
        return SessionPointageMapper.toDTO(session);
    }

    // Version corrigée : utilise la méthode simplifiée du repository
    public List<SessionPointageDTO> findByPartenaire(Integer idPartenaire) {
        return sessionPointageRepository.findByPartenaireIdPartenaire(idPartenaire)
                .stream()
                .map(SessionPointageMapper::toDTO)
                .toList();
    }
}