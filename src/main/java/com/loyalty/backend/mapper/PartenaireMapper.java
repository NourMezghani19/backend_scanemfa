package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Partenaire;

public class PartenaireMapper {

    public static PartenaireDTO toDTO(Partenaire p) {
        return new PartenaireDTO(
            p.getIdPartenaire(),
            p.getNomEtablissement(),
            toCodeReferenceDTO(p.getSecteurActivite()),
            toCodeReferenceDTO(p.getModePointage()),
            p.getAdresse(),
            p.getEmailContact(),
            p.getNumTelephone(),
            p.getLogo(),
            p.getDateCreation()
        );
    }

    private static CodeReferenceDTO toCodeReferenceDTO(CodeReference ref) {
        if (ref == null) return null;
        return new CodeReferenceDTO(
            ref.getIdRef(),
            ref.getRefDomaine(),
            ref.getRefAbrev(),
            ref.getRefValeur()
        );
    }
}