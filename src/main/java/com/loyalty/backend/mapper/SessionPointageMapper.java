package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.SessionPointageDTO;
import com.loyalty.backend.model.SessionPointage;

public class SessionPointageMapper {
    public static SessionPointageDTO toDTO(SessionPointage s) {
        return new SessionPointageDTO(
            s.getIdSession(),
            QrCodeMapper.toDTO(s.getQrCode()),
            PartenaireMapper.toDTO(s.getPartenaire()),
            s.getDateVisite(), 
            s.getHeureEntree(),
            s.getHeureSortie(),
            s.getDureeVisiteEnMinutes() 
        );
    }
}