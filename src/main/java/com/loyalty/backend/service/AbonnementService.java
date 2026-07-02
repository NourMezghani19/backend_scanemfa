// service/AbonnementService.java
package com.loyalty.backend.service;

import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.repository.AbonnementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbonnementService {

    private final AbonnementRepository abonnementRepository;

    public List<Abonnement> findAll() {
        return abonnementRepository.findAll();
    }

    public Abonnement findById(Integer id) {
        return abonnementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abonnement introuvable : " + id));
    }

    public List<Abonnement> findByUtilisateur(Integer idUtilisateur) {
        return abonnementRepository.findByUtilisateurIdUtilisateur(idUtilisateur);
    }

    // getAbonnementActifs() du diagramme UML
    public List<Abonnement> findAbonnementsActifs(Integer idPartenaire) {
        return abonnementRepository.findByPartenaireIdPartenaireAndDateFinAfter(idPartenaire, LocalDate.now());
    }

    // verifierValidite() du diagramme UML
    public boolean verifierValidite(Integer id) {
        Abonnement a = findById(id);
        return !a.getDateFin().isBefore(LocalDate.now());
    }

    // getJoursRestants() du diagramme UML
    public long getJoursRestants(Integer id) {
        Abonnement a = findById(id);
        return LocalDate.now().until(a.getDateFin()).getDays();
    }
}