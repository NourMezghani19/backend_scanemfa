package com.loyalty.backend.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit; // Pour le calcul de la durée

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "session_pointage")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SessionPointage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idSession;

    @ManyToOne
    @JoinColumn(name = "id_qr", nullable = false)
    private QrCode qrCode;

    @ManyToOne
    @JoinColumn(name = "id_partenaire", nullable = false)
    private Partenaire partenaire;

    @Column(name = "date_visite", nullable = false)
    private LocalDate dateVisite;

    @Column(name = "heure_entree", nullable = false)
    private LocalTime heureEntree;

    @Column(name = "heure_sortie")
    private LocalTime heureSortie;

    @JsonProperty("dureeVisite") 
    public Long getDureeVisiteEnMinutes() {
        if (this.heureEntree != null && this.heureSortie != null) {
            return ChronoUnit.MINUTES.between(this.heureEntree, this.heureSortie);
        }
        return null;
    }
}