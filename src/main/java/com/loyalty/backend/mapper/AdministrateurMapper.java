package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.AdministrateurDTO;
import com.loyalty.backend.model.Administrateur;

public class AdministrateurMapper {

    public static AdministrateurDTO toDTO(Administrateur a) {
        return new AdministrateurDTO(
            a.getIdAdmin(),
            a.getNom(),
            a.getEmail()
        );
    }
}