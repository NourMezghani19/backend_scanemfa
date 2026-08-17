package com.loyalty.backend.controller;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.PartenaireCreateDTO;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.dto.PartenaireUpdateDTO;
import com.loyalty.backend.dto.SecteurDTO;
import com.loyalty.backend.service.PartenaireService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

// ⚠️ Ce fichier n'existait pas dans ce que vous m'avez fourni.
// Si vous avez déjà un PartenaireController, ne remplacez pas le vôtre :
// copiez juste les 2 méthodes getSecteurs()/getModes() dedans.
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

    // Liste fermée des domaines, chacun avec son mode par défaut éventuel
    @GetMapping("/secteurs")
    public List<SecteurDTO> getSecteurs() {
        return partenaireService.findAllSecteurs();
    }

    // Les 5 modes disponibles (Accès continu, Billet unique, Carnet/crédits, Horodaté, Abonnement)
    @GetMapping("/modes")
    public List<CodeReferenceDTO> getModes() {
        return partenaireService.findAllModes();
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<PartenaireDTO> create(
            @RequestParam String nomEtablissement,
            @RequestParam Integer idSecteurActivite,
            @RequestParam(required = false) Integer idMode,
            @RequestParam String adresse,
            @RequestParam String emailContact,
            @RequestParam String numTelephone,
            @RequestParam(required = false) MultipartFile logo
    ) {
        PartenaireCreateDTO dto = new PartenaireCreateDTO(
                nomEtablissement, idSecteurActivite, idMode, adresse, emailContact, numTelephone, null
        );
        PartenaireDTO created = partenaireService.create(dto, logo);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public PartenaireDTO update(
            @PathVariable Integer id,
            @RequestParam String nomEtablissement,
            @RequestParam Integer idSecteurActivite,
            @RequestParam(required = false) Integer idMode,
            @RequestParam String adresse,
            @RequestParam String emailContact,
            @RequestParam String numTelephone,
            @RequestParam(required = false) MultipartFile logo
    ) {
        PartenaireUpdateDTO dto = new PartenaireUpdateDTO(
                nomEtablissement, idSecteurActivite, idMode, adresse, emailContact, numTelephone
        );
        return partenaireService.update(id, dto, logo);
    }

    @PatchMapping("/{id}/mot-de-passe")
    public ResponseEntity<Void> changerMotDePasse(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body
    ) {
        partenaireService.changerMotDePasse(id, body.get("ancien"), body.get("nouveau"));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        partenaireService.delete(id);
        return ResponseEntity.noContent().build();
    }
}