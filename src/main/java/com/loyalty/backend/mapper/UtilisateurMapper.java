package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.dto.UtilisateurDTO;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Utilisateur;

public class UtilisateurMapper {

    public static UtilisateurDTO toDTO(Utilisateur u) {
        return new UtilisateurDTO(
            u.getIdUtilisateur(),
            u.getNom(),
            u.getPrenom(),
            u.getEmail(),
            u.getTelephone(),
            u.getDateNaissance(),
            u.getDateInscription(),
            toGenreDTO(u.getGenre())
        );
    }

    private static CodeReferenceDTO toGenreDTO(CodeReference genre) {
        if (genre == null) return null;
        return new CodeReferenceDTO(
            genre.getIdRef(),
            genre.getRefDomaine(),
            genre.getRefAbrev(),
            genre.getRefValeur()
        );
    }
}