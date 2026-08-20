package com.loyalty.backend.repository;

import com.loyalty.backend.model.Abonnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AbonnementRepository extends JpaRepository<Abonnement, Integer> {

    List<Abonnement> findByPartenaireIdPartenaireAndDateFinAfter(Integer idPartenaire, LocalDate date);

    List<Abonnement> findByPartenaireIdPartenaireAndStatutAbonnementRefAbrev(Integer idPartenaire, String refAbrev);

    List<Abonnement> findByPartenaireIdPartenaireIn(List<Integer> idsPartenaire);

    List<Abonnement> findByPartenaireIdPartenaireAndDateFinGreaterThanEqualAndStatutAbonnementRefAbrev(
            Integer idPartenaire, LocalDate date, String refAbrev);

    List<Abonnement> findByPartenaireIdPartenaire(Integer idPartenaire);

    // NOURA / OPTIMISATION CHEVAUCHEMENT : Recherche par Partenaire ET par Type d'Abonnement
    List<Abonnement> findByPartenaireIdPartenaireAndTypeAbonnementIdTypeAbonnement(Integer idPartenaire, Integer idTypeAbonnement);

    List<Abonnement> findByTypeAbonnementIdTypeAbonnement(Integer idTypeAbonnement);

    long countByTypeAbonnementIdTypeAbonnement(Integer idTypeAbonnement);

    void deleteByTypeAbonnementIdTypeAbonnement(Integer idTypeAbonnement);

    List<Abonnement> findByPartenaireIdPartenaireAndDateFinGreaterThanEqualAndStatutAbonnementRefAbrevAndEstModeleTrue(
            Integer idPartenaire, LocalDate date, String refAbrev);

    List<Abonnement> findByPartenaireIdPartenaireAndEstModeleTrue(Integer idPartenaire);

    // Récupère TOUS les abonnements modèles (catalogue) d'un partenaire

}