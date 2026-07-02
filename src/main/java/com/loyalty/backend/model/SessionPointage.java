package com.loyalty.backend.model;

import java.time.LocalDateTime;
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

    @ManyToOne
    @JoinColumn(name = "id_action")
    private CodeReference action;
    @Column(name = "duree_visite")
    private Integer dureeVisite;

    @Column(name = "horodatage")
    private LocalDateTime horodatage = LocalDateTime.now();
}
