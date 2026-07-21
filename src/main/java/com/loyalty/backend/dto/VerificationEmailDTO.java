package com.loyalty.backend.dto;

public class VerificationEmailDTO {
    private boolean existe;
    private Integer idUtilisateur; // null si existe == false
    private String nomComplet;     // null si existe == false
    private boolean bloque;        // true si une demande/abonnement existe déjà chez ce partenaire
    private String message;        // message explicatif si bloque == true

    public VerificationEmailDTO() {}

    public VerificationEmailDTO(boolean existe, Integer idUtilisateur, String nomComplet,
                                 boolean bloque, String message) {
        this.existe = existe;
        this.idUtilisateur = idUtilisateur;
        this.nomComplet = nomComplet;
        this.bloque = bloque;
        this.message = message;
    }

    public boolean isExiste() { return existe; }
    public void setExiste(boolean existe) { this.existe = existe; }

    public Integer getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Integer idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }

    public boolean isBloque() { return bloque; }
    public void setBloque(boolean bloque) { this.bloque = bloque; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}