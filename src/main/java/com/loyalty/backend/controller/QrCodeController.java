package com.loyalty.backend.controller;

import com.loyalty.backend.dto.QrCodeDTO;
import com.loyalty.backend.service.QrCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/qrcode")
@RequiredArgsConstructor
public class QrCodeController {

    private final QrCodeService qrCodeService;

    @GetMapping
    public List<QrCodeDTO> getAll() {
        return qrCodeService.findAll();
    }

    @GetMapping("/{id}")
    public QrCodeDTO getById(@PathVariable Integer id) {
        return qrCodeService.findById(id);
    }

    @GetMapping("/{codeChiffre}/est-valide")
    public boolean estValide(@PathVariable String codeChiffre) {
        return qrCodeService.isValide(codeChiffre);
    }

    /**
     * Le QR code d'un utilisateur chez un partenaire donné (contrainte unique
     * en base : un seul QR par couple utilisateur/partenaire). Utilisé par
     * l'écran "Voir le QR code" dans MyPartnerDetailScreen.
     */
    @GetMapping("/utilisateur/{idUtilisateur}/partenaire/{idPartenaire}")
    public QrCodeDTO getByUtilisateurEtPartenaire(
            @PathVariable Integer idUtilisateur,
            @PathVariable Integer idPartenaire) {
        return qrCodeService.findByUtilisateurEtPartenaire(idUtilisateur, idPartenaire);
    }
}