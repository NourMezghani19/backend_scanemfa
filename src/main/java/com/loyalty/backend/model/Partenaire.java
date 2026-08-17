package com.loyalty.backend.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
@Entity
@Table(name = "partenaire")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Partenaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPartenaire;

    @Column(name = "nom_etablissement", nullable = false)
    private String nomEtablissement;

    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;

    private String adresse;

    @Column(name = "email_contact", unique = true, nullable = false)
    private String emailContact;

    @Column(name = "num_telephone")
    private String numTelephone;
    
    @Column(columnDefinition = "LONGTEXT")
    private String logo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_secteur_activite", nullable = false)
    private CodeReference secteurActivite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mode", nullable = false)
    private CodeReference mode;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();
}