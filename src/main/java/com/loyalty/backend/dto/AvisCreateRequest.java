package com.loyalty.backend.dto;

import lombok.Data;

@Data
public class AvisCreateRequest {
    private Integer note;
    private String commentaire;
}