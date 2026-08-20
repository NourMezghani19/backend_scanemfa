package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.QrCodeDTO;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.model.QrCode;

public class QrCodeMapper {

    /**
     * Résout l'abonnement lui-même à partir de qr.getInscription().getAbonnement(),
     * puis délègue à toDTO(qr, abonnement). Utilisé par QrCodeService, qui n'a
     * pas déjà l'abonnement sous la main.
     */
    public static QrCodeDTO toDTO(QrCode qr) {
        Inscription inscription = qr != null ? qr.getInscription() : null;
        Abonnement abonnement = inscription != null ? inscription.getAbonnement() : null;
        return toDTO(qr, abonnement);
    }

    /**
     * Variante utilisée par SessionPointageMapper, qui a déjà résolu
     * l'abonnement via s.getQrCode().getInscription().getAbonnement()
     * et le passe directement pour éviter de le refaire.
     */
    public static QrCodeDTO toDTO(QrCode qr, Abonnement abonnement) {
        if (qr == null) return null;

        return new QrCodeDTO(
            qr.getIdQr(),
            UtilisateurMapper.toDTO(qr.getUtilisateur()),
            PartenaireMapper.toDTO(qr.getPartenaire()),
            qr.getCodeChiffre(),
            toEtatDTO(qr.getEtat()),
            qr.getDateGeneration(),
            qr.getDateExpiration(),
            abonnement != null ? abonnement.getTitre() : null,
            abonnement != null ? abonnement.getDateDebut() : null,
            abonnement != null ? abonnement.getDateFin() : null,
            abonnement != null ? abonnement.getHeureDebut() : null,
            abonnement != null ? abonnement.getHeureFin() : null,
            abonnement != null ? abonnement.getNbUtilisationsMax() : null
        );
    }

    private static CodeReferenceDTO toEtatDTO(CodeReference etat) {
        if (etat == null) return null;
        return new CodeReferenceDTO(
            etat.getIdRef(),
            etat.getRefDomaine(),
            etat.getRefAbrev(),
            etat.getRefValeur()
        );
    }
}