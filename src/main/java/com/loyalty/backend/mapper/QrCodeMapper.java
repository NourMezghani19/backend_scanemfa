package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.QrCodeDTO;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.QrCode;

public class QrCodeMapper {

    public static QrCodeDTO toDTO(QrCode qr) {
        return new QrCodeDTO(
            qr.getIdQr(),
            UtilisateurMapper.toDTO(qr.getUtilisateur()),
            PartenaireMapper.toDTO(qr.getPartenaire()),
            qr.getCodeChiffre(),
            toEtatDTO(qr.getEtat()),
            qr.getDateGeneration(),
            qr.getDateExpiration()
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