package com.loyalty.backend.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
@Entity
@Table(name = "code_reference")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CodeReference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ref")
    private Integer idRef;

    @Column(name = "ref_domaine", nullable = false)
    private String refDomaine;

    @Column(name = "ref_abrev", nullable = false)
    private String refAbrev;

    @Column(name = "ref_valeur", nullable = false)
    private String refValeur;

    private String refDescription;

    @Column(name = "ordre_tri")
    private Integer ordreTri;
}