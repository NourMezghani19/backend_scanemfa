package com.loyalty.backend.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
@Entity
@Table(name = "type_abonnement")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TypeAbonnement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTypeAbonnement;

    @ManyToOne
    @JoinColumn(name = "id_partenaire", nullable = false)
    private Partenaire partenaire;

    @Column(nullable = false)
    private String nom;
    
}
