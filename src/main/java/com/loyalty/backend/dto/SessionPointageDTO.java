package com.loyalty.backend.dto;

import java.time.LocalDateTime;

public record SessionPointageDTO(
    Integer idSession,
    QrCodeDTO qrCode,
    PartenaireDTO partenaire,
    CodeReferenceDTO action,
    Integer dureeVisite,
    LocalDateTime horodatage
) {}