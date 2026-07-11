package com.loyalty.backend.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.loyalty.backend.dto.PartenaireCreateDTO;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.service.PartenaireService;
import lombok.RequiredArgsConstructor;
import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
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

    @PostMapping
    public ResponseEntity<PartenaireDTO> create(@RequestBody PartenaireCreateDTO request) {
        PartenaireDTO created = partenaireService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public PartenaireDTO update(@PathVariable Integer id, @RequestBody PartenaireCreateDTO request) {
        return partenaireService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        partenaireService.delete(id);
        return ResponseEntity.noContent().build();
    }
}