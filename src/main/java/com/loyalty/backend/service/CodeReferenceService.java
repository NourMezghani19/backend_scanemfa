// service/CodeReferenceService.java
package com.loyalty.backend.service;

import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.repository.CodeReferenceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CodeReferenceService {

    private final CodeReferenceRepository codeReferenceRepository;

    public List<CodeReference> findAll() {
        return codeReferenceRepository.findAll();
    }

    public CodeReference findById(Integer id) {
        return codeReferenceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Code référence introuvable : " + id));
    }

    public List<CodeReference> findByDomaine(String domaine) {
        return codeReferenceRepository.findByRefDomaine(domaine);
    }
}