// mapper/TypeAbonnementMapper.java
package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.model.TypeAbonnement;

public class TypeAbonnementMapper {

    public static TypeAbonnementDTO toDTO(TypeAbonnement t) {
        return new TypeAbonnementDTO(
            t.getIdTypeAbonnement(),
            PartenaireMapper.toDTO(t.getPartenaire()),
            t.getNom()
        );
    }
}