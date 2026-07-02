package com.loyalty.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loyalty.backend.model.CodeReference;

public interface CodeReferenceRepository extends JpaRepository<CodeReference, Integer> {
    Optional<CodeReference> findByRefDomaineAndRefAbrev(String domaine, String abrev);
}