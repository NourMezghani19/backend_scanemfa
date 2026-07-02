// repository/TypeAbonnementRepository.java
package com.loyalty.backend.repository;

import com.loyalty.backend.model.TypeAbonnement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TypeAbonnementRepository extends JpaRepository<TypeAbonnement, Integer> {
    List<TypeAbonnement> findByPartenaireIdPartenaire(Integer idPartenaire);
}