// repository/InscriptionRepository.java
package com.loyalty.backend.repository;

import com.loyalty.backend.model.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription, Integer> {
    List<Inscription> findByUtilisateurIdUtilisateur(Integer idUtilisateur);
    List<Inscription> findByPartenaireIdPartenaire(Integer idPartenaire);
}