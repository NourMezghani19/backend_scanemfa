package com.loyalty.backend.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "secteur_mode_defaut")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class SecteurModeDefaut {

    @Id
    @Column(name = "id_secteur_activite")
    private Integer idSecteurActivite;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id_secteur_activite")
    private CodeReference secteurActivite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mode_defaut", nullable = false)
    private CodeReference modeDefaut;
}