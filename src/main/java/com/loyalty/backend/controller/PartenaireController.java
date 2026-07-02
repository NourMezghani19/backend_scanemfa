package com.loyalty.backend.controller;

import org.springframework.web.bind.annotation.*;

import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.service.PartenaireService;

import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/partenaires")
@RequiredArgsConstructor
public class PartenaireController {

    private final PartenaireService partenaireService;

    @GetMapping
    public List<PartenaireDTO> getAll() {
        return partenaireService.findAll();
    }

    @GetMapping("/{id}")
    public PartenaireDTO getById(@PathVariable Integer id) {
        return partenaireService.findById(id);
    }
}