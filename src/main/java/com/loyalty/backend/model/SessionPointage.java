package com.loyalty.backend.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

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

    @Column(name = "heure_pause")
    private LocalTime heurePause;

    @Column(name = "heure_reprise")
    private LocalTime heureReprise;

    @Column(name = "heure_sortie")
    private LocalTime heureSortie;

    @JsonProperty("dureeVisite") 
    public Long getDureeVisiteEnMinutes() {
        if (this.heureEntree == null || this.heureSortie == null) {
            return null;
        }
        long dureeTotale = ChronoUnit.MINUTES.between(this.heureEntree, this.heureSortie);
        if (this.heurePause != null && this.heureReprise != null) {
            long dureePause = ChronoUnit.MINUTES.between(this.heurePause, this.heureReprise);
            return dureeTotale - dureePause;
        }
        return dureeTotale;
    }
}