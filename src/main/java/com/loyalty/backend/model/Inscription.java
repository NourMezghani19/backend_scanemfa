package com.loyalty.backend.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
@Entity
@Table(name = "inscription")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idInscription;

    @ManyToOne
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "id_partenaire", nullable = false)
    private Partenaire partenaire;
    
    @ManyToOne
@JoinColumn(name = "id_abonnement")
private Abonnement abonnement; // nullable — un membre peut être inscrit sans abonnement payant

    @Column(name = "date_inscription")
    private LocalDateTime dateInscription = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "id_statut_inscription")
    private CodeReference statutInscription;
}
