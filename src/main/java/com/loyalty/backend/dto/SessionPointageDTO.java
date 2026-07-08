package com.loyalty.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record SessionPointageDTO(
    Integer idSession,
    QrCodeDTO qrCode,
    PartenaireDTO partenaire,
    LocalTime heureEntree,
    LocalTime heureSortie,
    Integer dureeVisite
) {}