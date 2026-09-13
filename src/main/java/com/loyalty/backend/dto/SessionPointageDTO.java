package com.loyalty.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record SessionPointageDTO(
    Integer idSession,
    QrCodeDTO qrCode,
    PartenaireDTO partenaire,
    LocalDate dateVisite, 
    LocalTime heureEntree,
    LocalTime heurePause,
    LocalTime heureReprise,
    LocalTime heureSortie,
    Long dureeVisite 
) {}