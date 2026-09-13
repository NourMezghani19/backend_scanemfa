package com.loyalty.backend.service;

import com.loyalty.backend.dto.SessionPointageDTO;
import com.loyalty.backend.mapper.SessionPointageMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.model.QrCode;
import com.loyalty.backend.model.SessionPointage;
import com.loyalty.backend.repository.AbonnementRepository;
import com.loyalty.backend.repository.InscriptionRepository;
import com.loyalty.backend.repository.QrCodeRepository;
import com.loyalty.backend.repository.SessionPointageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionPointageService {

    private final SessionPointageRepository sessionPointageRepository;
    private final QrCodeRepository qrCodeRepository;
    private final InscriptionRepository inscriptionRepository;
    private final AbonnementRepository abonnementRepository;

    public List<SessionPointageDTO> findAll() {
        return sessionPointageRepository.findAll()
                .stream()
                .map(SessionPointageMapper::toDTO)
                .toList();
    }

    public SessionPointageDTO findById(Integer id) {
        SessionPointage session = sessionPointageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Session introuvable : " + id));
        return SessionPointageMapper.toDTO(session);
    }

    public List<SessionPointageDTO> findByPartenaire(Integer idPartenaire) {
        return sessionPointageRepository.findByPartenaireIdPartenaire(idPartenaire)
                .stream()
                .map(SessionPointageMapper::toDTO)
                .toList();
    }
    public List<SessionPointageDTO> findByPartenaireAndPeriode(Integer idPartenaire, LocalDateTime debut, LocalDateTime fin) {
    return sessionPointageRepository
        .findByPartenaireIdPartenaireAndDateVisiteBetween(idPartenaire, debut.toLocalDate(), fin.toLocalDate())
        .stream()
        .map(SessionPointageMapper::toDTO)
        .toList();
}

    /**
     * Enregistre un scan de QR code. Le comportement depend du mode de pointage
     * du partenaire (id_mode_pointage) :
     * - BILLET_UNIQUE : un seul scan autorise pour toute la duree de vie du QR
     * - CARNET_CREDITS : chaque scan consomme un credit de l'abonnement de
     *   l'utilisateur ; rejete si le nombre de credits est atteint
     * - ABONNEMENT_ILLIMITE : chaque scan cree une nouvelle entree consommee,
     *   pas de sortie, pas de limite
     * - HORODATE : bascule Entree/Sortie (1er scan du jour = entree, 2e = sortie)
     * - ACCES_CONTINU : cycle Entree -> Pause -> Reprise -> Sortie (4 scans)
     */
    public SessionPointageDTO enregistrerScan(Integer idPartenaire, String codeChiffre) {
        QrCode qr = qrCodeRepository.findByCodeChiffre(codeChiffre)
                .orElseThrow(() -> new EntityNotFoundException("QR code invalide"));

        if (!qr.getPartenaire().getIdPartenaire().equals(idPartenaire)) {
            throw new IllegalArgumentException("Ce QR code n'appartient pas a ce partenaire");
        }

        if (qr.getEtat() == null || !"ACTIF".equals(qr.getEtat().getRefAbrev())) {
            throw new IllegalArgumentException("Ce QR code est inactif");
        }

        if (qr.getDateExpiration() != null && qr.getDateExpiration().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Ce QR code a expire");
        }

        String mode = qr.getPartenaire().getModePointage() != null
                ? qr.getPartenaire().getModePointage().getRefAbrev()
                : null;

        if (mode == null) {
            throw new IllegalArgumentException("Aucun mode de pointage configure pour ce partenaire");
        }

        return switch (mode) {
            case "BILLET_UNIQUE" -> scannerBilletUnique(qr);
            case "CARNET_CREDITS" -> scannerCarnetCredits(qr);
            case "ABONNEMENT_ILLIMITE" -> scannerEntreeSimple(qr);
            case "HORODATE" -> scannerEntreeSortie(qr);
            case "ACCES_CONTINU" -> scannerAccesContinu(qr);
            default -> throw new IllegalArgumentException("Mode de pointage inconnu : " + mode);
        };
    }

    // BILLET_UNIQUE : un seul scan pour toute la duree de vie du QR
    private SessionPointageDTO scannerBilletUnique(QrCode qr) {
        boolean dejaUtilise = !sessionPointageRepository
                .findByQrCodeIdQrOrderByHeureEntreeDesc(qr.getIdQr())
                .isEmpty();
        if (dejaUtilise) {
            throw new IllegalArgumentException("Ce billet a deja ete utilise");
        }
        return creerNouvelleSession(qr);
    }

    // CARNET_CREDITS : chaque scan consomme un credit de l'abonnement de l'utilisateur
    private SessionPointageDTO scannerCarnetCredits(QrCode qr) {
        Inscription inscription = inscriptionRepository
                .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
                        qr.getUtilisateur().getIdUtilisateur(), qr.getPartenaire().getIdPartenaire())
                .orElseThrow(() -> new IllegalArgumentException("Aucun abonnement trouve pour cet utilisateur"));

        Abonnement abonnement = inscription.getAbonnement();
        if (abonnement == null) {
            throw new IllegalArgumentException("Aucun abonnement associe a cette inscription");
        }

        if (abonnement.getNombreCredits() != null
                && abonnement.getCreditsUtilises() >= abonnement.getNombreCredits()) {
            throw new IllegalArgumentException("Tous les credits de cet abonnement ont ete utilises");
        }

        abonnement.setCreditsUtilises(abonnement.getCreditsUtilises() + 1);
        abonnementRepository.save(abonnement);
        return creerNouvelleSession(qr);
    }

    // ABONNEMENT_ILLIMITE : chaque scan cree une nouvelle entree consommee
    // (pas de sortie, pas de duree, pas de limite)
    private SessionPointageDTO scannerEntreeSimple(QrCode qr) {
        return creerNouvelleSession(qr);
    }

    // HORODATE : bascule Entree / Sortie selon la session du jour, sans pause
    private SessionPointageDTO scannerEntreeSortie(QrCode qr) {
        SessionPointage sessionDuJour = trouverSessionDuJourOuverte(qr);

        if (sessionDuJour != null && sessionDuJour.getHeureSortie() == null) {
            sessionDuJour.setHeureSortie(LocalTime.now());
            return SessionPointageMapper.toDTO(sessionPointageRepository.save(sessionDuJour));
        }
        return creerNouvelleSession(qr);
    }

    // ACCES_CONTINU : cycle Entree -> Pause -> Reprise -> Sortie (4 scans)
    private SessionPointageDTO scannerAccesContinu(QrCode qr) {
        SessionPointage sessionDuJour = trouverSessionDuJourOuverte(qr);

        if (sessionDuJour == null) {
            return creerNouvelleSession(qr);
        }
        if (sessionDuJour.getHeurePause() == null) {
            sessionDuJour.setHeurePause(LocalTime.now());
        } else if (sessionDuJour.getHeureReprise() == null) {
            sessionDuJour.setHeureReprise(LocalTime.now());
        } else {
            sessionDuJour.setHeureSortie(LocalTime.now());
        }
        return SessionPointageMapper.toDTO(sessionPointageRepository.save(sessionDuJour));
    }

    // Session du jour non encore cloturee (heure_sortie null) pour ce QR, s'il y en a une
    private SessionPointage trouverSessionDuJourOuverte(QrCode qr) {
        LocalDate aujourdHui = LocalDate.now();
        return sessionPointageRepository
                .findByQrCodeIdQrOrderByHeureEntreeDesc(qr.getIdQr())
                .stream()
                .filter(s -> s.getDateVisite().isEqual(aujourdHui) && s.getHeureSortie() == null)
                .findFirst()
                .orElse(null);
    }

    private SessionPointageDTO creerNouvelleSession(QrCode qr) {
        SessionPointage session = new SessionPointage();
        session.setQrCode(qr);
        session.setPartenaire(qr.getPartenaire());
        session.setDateVisite(LocalDate.now());
        session.setHeureEntree(LocalTime.now());
        return SessionPointageMapper.toDTO(sessionPointageRepository.save(session));
    }
}