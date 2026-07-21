package com.loyalty.backend.dto;

import java.time.LocalDate;

/**
 * Envoyé par le partenaire depuis "Ajouter un utilisateur", APRÈS l'étape de
 * vérification d'email (GET /api/utilisateurs/verifier-email) qui a déjà
 * résolu idUtilisateurCible côté client.
 *
 * idPartenaire n'est plus dans le DTO : il est déduit côté serveur à partir
 * du partenaire authentifié (voir InscriptionController.creerDemande), pour
 * ne jamais faire confiance à un idPartenaire fourni par le client.
 */
public record DemandeInscriptionDTO(
    Integer idUtilisateurCible,
    Integer idAbonnement
) {}