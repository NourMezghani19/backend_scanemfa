package com.loyalty.backend.service;

import com.loyalty.backend.dto.QrCodeDTO;
import com.loyalty.backend.mapper.QrCodeMapper;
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
public QrCodeDTO findByUtilisateurEtPartenaire(Integer idUtilisateur, Integer idPartenaire) {
    QrCode qr = qrCodeRepository
            .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(idUtilisateur, idPartenaire)
            .orElseThrow(() -> new EntityNotFoundException(
                    "Aucun QR code pour cet utilisateur chez ce partenaire"));
    return QrCodeMapper.toDTO(qr);
}
    public List<QrCodeDTO> findAll() {
        return qrCodeRepository.findAll()
                .stream()
                .map(QrCodeMapper::toDTO)
                .toList();
    }

    public QrCodeDTO findById(Integer id) {
        QrCode qr = qrCodeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("QR code introuvable : " + id));
        return QrCodeMapper.toDTO(qr);
    }

    public boolean isValide(String codeChiffre) {
        QrCode qr = qrCodeRepository.findByCodeChiffre(codeChiffre)
                .orElseThrow(() -> new EntityNotFoundException("QR code invalide"));
        return qr.getDateExpiration() == null
                || qr.getDateExpiration().isAfter(java.time.LocalDateTime.now());
    }
}