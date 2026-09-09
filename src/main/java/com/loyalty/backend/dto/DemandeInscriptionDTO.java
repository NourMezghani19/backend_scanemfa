package com.loyalty.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemandeInscriptionDTO {

    private Integer idUtilisateurCible;
    private Integer idAbonnement;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate dateDebut;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate dateFin;

    // Méthodes de compatibilité avec la syntaxe record (utilisée dans InscriptionService)
    public Integer idUtilisateurCible() {
        return this.idUtilisateurCible;
    }

    public Integer idAbonnement() {
        return this.idAbonnement;
    }

    public LocalDate dateDebut() {
        return this.dateDebut;
    }

    public LocalDate dateFin() {
        return this.dateFin;
    }
}