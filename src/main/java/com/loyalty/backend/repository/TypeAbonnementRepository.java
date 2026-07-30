package com.loyalty.backend.repository;

import com.loyalty.backend.model.TypeAbonnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TypeAbonnementRepository extends JpaRepository<TypeAbonnement, Integer> {
    List<TypeAbonnement> findByPartenaireIdPartenaire(Integer idPartenaire);
    // Vérifie si le nom existe déjà pour un partenaire (pour la création)
   boolean existsByNomAndPartenaireIdPartenaire(String nom, Integer idPartenaire);
boolean existsByNomAndPartenaireIdPartenaireAndIdTypeAbonnementNot(String nom, Integer idPartenaire, Integer idTypeAbonnement);}