package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.SessionPointageDTO;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.SessionPointage;

public class SessionPointageMapper {
    public static SessionPointageDTO toDTO(SessionPointage s) {
        return new SessionPointageDTO(
            s.getIdSession(),
            QrCodeMapper.toDTO(s.getQrCode()),
            PartenaireMapper.toDTO(s.getPartenaire()),
            s.getDateVisite(), 
            s.getHeureEntree(),
            s.getHeurePause(),
            s.getHeureReprise(),
            s.getHeureSortie(),
            s.getDureeVisiteEnMinutes() 
        );
    }

    private static CodeReferenceDTO toActionDTO(CodeReference action) {
        if (action == null) return null;
        return new CodeReferenceDTO(
            action.getIdRef(),
            action.getRefDomaine(),
            action.getRefAbrev(),
            action.getRefValeur()
        );
    }
}