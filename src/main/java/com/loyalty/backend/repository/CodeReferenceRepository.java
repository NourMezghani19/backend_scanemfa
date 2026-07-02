// repository/CodeReferenceRepository.java
package com.loyalty.backend.repository;

import com.loyalty.backend.model.CodeReference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CodeReferenceRepository extends JpaRepository<CodeReference, Integer> {
    Optional<CodeReference> findByRefDomaineAndRefAbrev(String domaine, String abrev);
    List<CodeReference> findByRefDomaine(String domaine);
}