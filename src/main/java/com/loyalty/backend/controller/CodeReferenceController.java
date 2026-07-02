// controller/CodeReferenceController.java
package com.loyalty.backend.controller;

import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.service.CodeReferenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/code-reference")
@RequiredArgsConstructor
public class CodeReferenceController {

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
    public List<CodeReference> getByDomaine(@PathVariable String domaine) {
        return codeReferenceService.findByDomaine(domaine);
    }
}