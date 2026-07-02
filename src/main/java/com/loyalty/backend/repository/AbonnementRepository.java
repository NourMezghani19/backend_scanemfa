package com.loyalty.backend.repository;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loyalty.backend.model.Abonnement;
public interface AbonnementRepository extends JpaRepository<Abonnement, Integer> {
    List<Abonnement> findByUtilisateurIdUtilisateur(Integer idUtilisateur);
    List<Abonnement> findByPartenaireIdPartenaireAndDateFinAfter(Integer idPartenaire, LocalDate date);
}