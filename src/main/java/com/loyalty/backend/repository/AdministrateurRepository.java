// repository/AdministrateurRepository.java
package com.loyalty.backend.repository;

import com.loyalty.backend.model.Administrateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdministrateurRepository extends JpaRepository<Administrateur, Integer> {
    Optional<Administrateur> findByEmail(String email);
}