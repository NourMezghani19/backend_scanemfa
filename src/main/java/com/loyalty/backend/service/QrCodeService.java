package com.loyalty.backend.service;

import com.loyalty.backend.dto.QrCodeDTO;
import com.loyalty.backend.mapper.QrCodeMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.model.QrCode;
import com.loyalty.backend.repository.InscriptionRepository;
import com.loyalty.backend.repository.QrCodeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QrCodeService {

    private final QrCodeRepository qrCodeRepository;
    private final InscriptionRepository inscriptionRepository; // Injecté pour retrouver l'abonnement

    public QrCodeDTO findByUtilisateurEtPartenaire(Integer idUtilisateur, Integer idPartenaire) {
        QrCode qr = qrCodeRepository
                .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(idUtilisateur, idPartenaire)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun QR code pour cet utilisateur chez ce partenaire"));

        // Récupération de l'abonnement via l'inscription
        Abonnement abonnement = inscriptionRepository
                .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(idUtilisateur, idPartenaire)
                .map(Inscription::getAbonnement)
                .orElse(null);

        return QrCodeMapper.toDTO(qr, abonnement);
    }

    public List<QrCodeDTO> findAll() {
        return qrCodeRepository.findAll()
                .stream()
                .map(qr -> {
                    Abonnement abonnement = inscriptionRepository
                            .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
                                    qr.getUtilisateur().getIdUtilisateur(), 
                                    qr.getPartenaire().getIdPartenaire())
                            .map(Inscription::getAbonnement)
                            .orElse(null);
                    return QrCodeMapper.toDTO(qr, abonnement);
                })
                .toList();
    }

    public QrCodeDTO findById(Integer id) {
        QrCode qr = qrCodeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("QR code introuvable : " + id));

        Abonnement abonnement = inscriptionRepository
                .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
                        qr.getUtilisateur().getIdUtilisateur(), 
                        qr.getPartenaire().getIdPartenaire())
                .map(Inscription::getAbonnement)
                .orElse(null);

        return QrCodeMapper.toDTO(qr, abonnement);
    }

    public boolean isValide(String codeChiffre) {
        QrCode qr = qrCodeRepository.findByCodeChiffre(codeChiffre)
                .orElseThrow(() -> new EntityNotFoundException("QR code invalide"));
        return qr.getDateExpiration() == null
                || qr.getDateExpiration().isAfter(LocalDateTime.now());
    }
}