package com.loyalty.backend.repository;

import com.loyalty.backend.model.CodeReinitialisation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CodeReinitialisationRepository extends JpaRepository<CodeReinitialisation, Integer> {

    Optional<CodeReinitialisation> findTopByEmailAndUtiliseFalseOrderByDateCreationDesc(String email);
}