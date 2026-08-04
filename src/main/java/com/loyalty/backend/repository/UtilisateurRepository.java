package com.loyalty.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loyalty.backend.model.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {
    Optional<Utilisateur> findByEmail(String email);
        Optional<Utilisateur> findByTelephone(String telephone);
    // Vérifications d'unicité pour les utilisateurs / membres
    boolean existsByEmail(String email);
    boolean existsByTelephone(String telephone);

}
