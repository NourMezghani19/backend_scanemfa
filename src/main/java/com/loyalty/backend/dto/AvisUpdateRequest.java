package com.loyalty.backend.dto;

import lombok.Data;

@Data
public class AvisUpdateRequest {
    private Integer note;
    private String commentaire;
}