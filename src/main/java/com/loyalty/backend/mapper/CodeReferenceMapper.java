package com.loyalty.backend.mapper;

import com.loyalty.backend.dto.CodeReferenceDTO;
import com.loyalty.backend.model.CodeReference;

public class CodeReferenceMapper {

    public static CodeReferenceDTO toDTO(CodeReference entity) {
        if (entity == null) return null;
        return new CodeReferenceDTO(
            entity.getIdRef(),
            entity.getRefDomaine(),
            entity.getRefAbrev(),
            entity.getRefValeur()
        );
    }
}