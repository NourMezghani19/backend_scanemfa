// service/SessionPointageService.java
package com.loyalty.backend.service;

import com.loyalty.backend.model.SessionPointage;
import com.loyalty.backend.repository.SessionPointageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionPointageService {

    private final SessionPointageRepository sessionPointageRepository;

    public List<SessionPointage> findAll() {
        return sessionPointageRepository.findAll();
    }

    public SessionPointage findById(Integer id) {
        return sessionPointageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Session introuvable : " + id));
    }

    // getSessionsParPeriode() du diagramme UML
    public List<SessionPointage> findByPeriode(Integer idPartenaire, LocalDateTime debut, LocalDateTime fin) {
        return sessionPointageRepository.findByPartenaireIdPartenaireAndHorodatageBetween(idPartenaire, debut, fin);
    }
}