package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.SessionPointageDTO;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.SessionPointage;

public class SessionPointageMapper {

    public static SessionPointageDTO toDTO(SessionPointage s) {
        if (s == null) return null;

        // Récupération sécurisée de l'abonnement via QrCode (si QrCode possède la relation)
        Abonnement abonnement = null;
        if (s.getQrCode() != null && s.getQrCode().getInscription() != null) {
            abonnement = s.getQrCode().getInscription().getAbonnement();
        }

        return new SessionPointageDTO(
            s.getIdSession(),
            QrCodeMapper.toDTO(s.getQrCode(), abonnement),
            PartenaireMapper.toDTO(s.getPartenaire()),
            s.getDateVisite(), 
            s.getHeureEntree(),
            s.getHeureSortie(),
            s.getDureeVisiteEnMinutes() 
        );
    }
}