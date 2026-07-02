package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.model.Partenaire;

public class PartenaireMapper {

    public static PartenaireDTO toDTO(Partenaire p) {
        return new PartenaireDTO(
            p.getIdPartenaire(),
            p.getNomEtablissement(),
            p.getSecteurActivite(),
            p.getAdresse(),
            p.getEmailContact(),
            p.getNumTelephone(),
            p.getLogo(),
            p.getDateCreation()
        );
    }
}