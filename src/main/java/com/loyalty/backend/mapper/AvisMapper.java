package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.AvisAdminDTO;
import com.loyalty.backend.dto.AvisDTO;
import com.loyalty.backend.dto.AvisPartenaireDTO;
import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.model.Avis;
import com.loyalty.backend.model.CodeReference;

public class AvisMapper {

    public static AvisDTO toDTO(Avis a) {
        return new AvisDTO(
            a.getIdAvis(),
            a.getPartenaire().getNomEtablissement(),
            a.getNote().intValue(),
            a.getCommentaire(),
            a.getDateAvis()
        );
    }

    public static AvisPartenaireDTO toPartenaireDTO(Avis a) {
        return new AvisPartenaireDTO(
            a.getIdAvis(),
            a.getNote().intValue(),
            a.getCommentaire(),
            a.getDateAvis(),
            toStatutDTO(a.getStatutAvis())
        );
    }

    public static AvisAdminDTO toAdminDTO(Avis a) {
        return new AvisAdminDTO(
            a.getIdAvis(),
            PartenaireMapper.toDTO(a.getPartenaire()),
            a.getNote().intValue(),
            a.getCommentaire(),
            a.getDateAvis(),
            toStatutDTO(a.getStatutAvis())
        );
    }

    private static CodeReferenceDTO toStatutDTO(CodeReference statut) {
        if (statut == null) return null;
        return new CodeReferenceDTO(
            statut.getIdRef(),
            statut.getRefDomaine(),
            statut.getRefAbrev(),
            statut.getRefValeur()
        );
    }
}