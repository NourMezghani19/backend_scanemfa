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
}