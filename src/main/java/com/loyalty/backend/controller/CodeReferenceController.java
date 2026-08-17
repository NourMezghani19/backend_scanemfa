package com.loyalty.backend.controller;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.repository.CodeReferenceRepository;
import com.loyalty.backend.service.CodeReferenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/codes-reference")
@RequiredArgsConstructor
public class CodeReferenceController {

    private final CodeReferenceRepository codeReferenceRepository;
    private final CodeReferenceService codeReferenceService;

    @GetMapping
    public List<CodeReference> getAll() {
        return codeReferenceService.findAll();
    }

    @GetMapping("/{id}")
    public CodeReference getById(@PathVariable Integer id) {
        return codeReferenceService.findById(id);
    }

    @GetMapping("/domaine/{domaine}")
    public List<CodeReferenceDTO> getByDomaine(@PathVariable String domaine) {
        return codeReferenceRepository.findByRefDomaineOrderByOrdreTriAsc(domaine)
                .stream()
                .map(cr -> new CodeReferenceDTO(cr.getIdRef(), cr.getRefDomaine(), cr.getRefAbrev(), cr.getRefValeur()))
                .toList();
    }
}