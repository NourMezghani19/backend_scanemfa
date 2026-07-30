package com.loyalty.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UtilisateurRequestDTO {
    private String nom;
    private String prenom;
    private String email;
    private Integer idPartenaire;
    private Integer idAbonnement;
}