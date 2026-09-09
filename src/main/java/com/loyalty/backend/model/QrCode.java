package com.loyalty.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "qr_code")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class QrCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idQr;

    // AJOUT : Lien vers l'inscription pour récupérer l'abonnement et ses dates
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_inscription")
    private Inscription inscription;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_partenaire", nullable = false)
    private Partenaire partenaire;

    @Column(name = "code_chiffre", unique = true, nullable = false, columnDefinition = "TEXT")
    private String codeChiffre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_etat")
    private CodeReference etat;

    @Column(name = "date_generation")
    private LocalDateTime dateGeneration = LocalDateTime.now();

    @Column(name = "date_expiration")
    private LocalDateTime dateExpiration;
}