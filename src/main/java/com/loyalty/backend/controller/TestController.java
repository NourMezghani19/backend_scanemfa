package com.loyalty.backend.controller;

import com.loyalty.backend.model.CodeReinitialisation;
import com.loyalty.backend.repository.CodeReinitialisationRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@Profile("test")
public class TestController {

    private final CodeReinitialisationRepository codeRepository;

    public TestController(CodeReinitialisationRepository codeRepository) {
        this.codeRepository = codeRepository;
    }

    @GetMapping("/test/last-code")
    public ResponseEntity<?> getLastCode(@RequestParam String email) {
        Optional<CodeReinitialisation> codeOpt =
                codeRepository.findTopByEmailAndUtiliseFalseOrderByDateCreationDesc(email);

        if (codeOpt.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Aucun code trouvé pour cet email."));
        }

        return ResponseEntity.ok(Map.of("code", codeOpt.get().getCode()));
    }
}