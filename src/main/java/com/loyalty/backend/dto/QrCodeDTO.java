package com.loyalty.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * ⚠️ Je suppose que QrCodeDTO est un record positionnel, comme le suggère
 * l'appel `new QrCodeDTO(...)` dans le mapper existant. Si c'est en réalité
 * une classe avec builder/setters, dis-le-moi et j'adapte.
 *
 * Champs ajoutés (venant de inscription -> abonnement) :
 *   titre, dateDebut, dateFin, heureDebut, heureFin, nbUtilisationsMax
 * Ils sont tous null si le partenaire est en mode ACCES_CONTINU (normal,
 * l'abonnement Mimers n'a pas ces valeurs), ou si le QR code n'a pas encore
 * d'inscription liée (id_inscription NULL en base).
 */
public record QrCodeDTO(
    Integer idQr,
    UtilisateurDTO utilisateur,
    PartenaireDTO partenaire,
    String codeChiffre,
    CodeReferenceDTO etat,
    LocalDateTime dateGeneration,
    LocalDateTime dateExpiration,
    String titre,
    LocalDate dateDebut,
    LocalDate dateFin,
    LocalTime heureDebut,
    LocalTime heureFin,
    Integer nbUtilisationsMax
) {}