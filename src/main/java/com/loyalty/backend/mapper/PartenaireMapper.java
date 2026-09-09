package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.PartenaireDTO;
import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.model.CodeReference;

public class PartenaireMapper {

    public static PartenaireDTO toDTO(Partenaire p) {
        return new PartenaireDTO(
            p.getIdPartenaire(),
            p.getNomEtablissement(),
            toCodeRefDTO(p.getSecteurActivite()),
            p.getAdresse(),
            p.getEmailContact(),
            p.getNumTelephone(),
            p.getLogo(),
            toCodeRefDTO(p.getMode()),
            p.getDateCreation()
        );
    }

    private static CodeReferenceDTO toCodeRefDTO(CodeReference ref) {
    if (ref == null) return null;
    return new CodeReferenceDTO(ref.getIdRef(), ref.getRefDomaine(), ref.getRefAbrev(), ref.getRefValeur());
}
}