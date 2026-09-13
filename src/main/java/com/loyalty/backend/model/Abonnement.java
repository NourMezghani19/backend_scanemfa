package com.loyalty.backend.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
@Entity
@Table(name = "abonnement")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Abonnement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAbonnement;

    
    @ManyToOne
    @JoinColumn(name = "id_partenaire", nullable = false)
    private Partenaire partenaire;

    @ManyToOne
    @JoinColumn(name = "id_type_abonnement", nullable = false)
    private TypeAbonnement typeAbonnement;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @ManyToOne
    @JoinColumn(name = "id_statut_abonnement")
    private CodeReference statutAbonnement;

    @Column(nullable = false)
    private Float prix;

    private String description;

    @Transient
    public long getDureeVisiteJours() {
        return ChronoUnit.DAYS.between(dateDebut, dateFin);
    }
    @ManyToOne
@JoinColumn(name = "id_abonnement_modele")
private Abonnement abonnementModele; // null pour un catalogue, renseigné pour un clone
    @Column(name = "est_modele", nullable = false)
private boolean estModele = true; // true = bloc catalogue (géré par le partenaire) ; false = instance clonée pour un utilisateur

    @Column(name = "nombre_credits")
    private Integer nombreCredits; // null = pas de limite (mode Carnet/credits uniquement)

    @Column(name = "credits_utilises", nullable = false)
    private Integer creditsUtilises = 0;
}