package com.loyalty.backend.controller;

import org.springframework.web.bind.annotation.*;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.service.PartenaireService;
import lombok.RequiredArgsConstructor;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/public/partenaires")
@RequiredArgsConstructor
public class PartenairePublicController {

    private final PartenaireService partenaireService;

    @GetMapping
    public List<PartenaireDTO> getAllPublic() {
        return partenaireService.findAll();
    }
}