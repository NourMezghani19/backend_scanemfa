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

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @ManyToOne
    @JoinColumn(name = "id_statut_abonnement")
    private CodeReference statutAbonnement;

    @Column(nullable = false)
    private Float prix;

    private String description;

    @Transient
    public Long getDureeVisiteJours() {
    if (dateDebut == null || dateFin == null) return null;
    return ChronoUnit.DAYS.between(dateDebut, dateFin);
}
@Column(name = "nb_utilisations_max")
private Integer nbUtilisationsMax;
    @Column(name = "est_modele", nullable = false)
    private boolean estModele = true; // true = bloc catalogue (géré par le partenaire) ; false = instance clonée pour un utilisateur
    @Column(name = "titre")
private String titre;
 
@Column(name = "heure_debut")
private java.time.LocalTime heureDebut;
 
@Column(name = "heure_fin")
private java.time.LocalTime heureFin;
}