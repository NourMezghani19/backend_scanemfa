// service/QrCodeService.java (findAll/findById ajoutés à ce qu'on a déjà pour le scan)
package com.loyalty.backend.service;

import com.loyalty.backend.model.QrCode;
import com.loyalty.backend.repository.QrCodeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QrCodeService {

    private final QrCodeRepository qrCodeRepository;

    public List<QrCode> findAll() {
        return qrCodeRepository.findAll();
    }

    public QrCode findById(Integer id) {
        return qrCodeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("QR code introuvable : " + id));
    }

    // isValide() du diagramme UML
    public boolean isValide(String codeChiffre) {
        QrCode qr = qrCodeRepository.findByCodeChiffre(codeChiffre)
                .orElseThrow(() -> new EntityNotFoundException("QR code invalide"));
        return qr.getDateExpiration() == null
                || qr.getDateExpiration().isAfter(java.time.LocalDateTime.now());
    }
}