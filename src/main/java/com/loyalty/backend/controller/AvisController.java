package com.loyalty.backend.controller;

import org.springframework.web.bind.annotation.*;
import com.loyalty.backend.dto.AvisDTO;
import com.loyalty.backend.service.AvisService;
import lombok.RequiredArgsConstructor;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/public/avis")
@RequiredArgsConstructor
public class AvisController {

    private final AvisService avisService;

    @GetMapping
    public List<AvisDTO> getAvisPublies() {
        return avisService.findAvisPublies();
    }
}