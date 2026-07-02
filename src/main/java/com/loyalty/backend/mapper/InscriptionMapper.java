package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.InscriptionDTO;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Inscription;

public class InscriptionMapper {

    public static InscriptionDTO toDTO(Inscription i) {
        return new InscriptionDTO(
            i.getIdInscription(),
            UtilisateurMapper.toDTO(i.getUtilisateur()),
            PartenaireMapper.toDTO(i.getPartenaire()),
            i.getDateInscription(),
            toStatutDTO(i.getStatutInscription())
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