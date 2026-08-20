package com.loyalty.backend.service;

import com.loyalty.backend.dto.DemandeEnAttenteDTO;
import com.loyalty.backend.dto.DemandeInscriptionDTO;
import com.loyalty.backend.dto.InscriptiondetailDTO;
import com.loyalty.backend.mapper.InscriptionMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.model.QrCode;
import com.loyalty.backend.model.Utilisateur;
import com.loyalty.backend.repository.AbonnementRepository;
import com.loyalty.backend.repository.CodeReferenceRepository;
import com.loyalty.backend.repository.InscriptionRepository;
import com.loyalty.backend.repository.PartenaireRepository;
import com.loyalty.backend.repository.QrCodeRepository;
import com.loyalty.backend.repository.UtilisateurRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InscriptionService {

    private static final String STATUT_DOMAINE = "STATUT_INSCRIPTION";

    // Modes qui se basent sur des périodes (dates début/fin)
    private static final Set<String> MODES_A_PERIODE = Set.of("BILLET_UNIQUE", "HORODATE", "ABONNEMENT");

    // Statuts d'abonnement qui "libèrent" l'utilisateur
    private static final Set<String> STATUTS_NON_BLOQUANTS = Set.of("EXPIRE", "REFUSE");

    private final InscriptionRepository inscriptionRepository;
    private final CodeReferenceRepository codeReferenceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PartenaireRepository partenaireRepository;
    private final AbonnementRepository abonnementRepository;
    private final QrCodeRepository qrCodeRepository;

    @Transactional(readOnly = true)
    public List<DemandeEnAttenteDTO> findDemandesEnAttente(Integer idUtilisateur) {
        return inscriptionRepository
                .findByUtilisateur_IdUtilisateurAndAbonnement_StatutAbonnement_RefAbrev(idUtilisateur, "EN_ATTENTE")
                .stream()
                .map(InscriptionMapper::toDemandeEnAttenteDTO)
                .collect(Collectors.toList());
    }

    public InscriptiondetailDTO findById(Integer id) {
        return InscriptionMapper.toDTO(findEntityById(id));
    }

    public InscriptiondetailDTO toggleStatutMembre(Integer id) {
        Inscription i = findEntityById(id);
        boolean estActif = i.getStatutInscription() != null
                && "ACTIF".equals(i.getStatutInscription().getRefAbrev());
        String nouveauStatut = estActif ? "INACTIF" : "ACTIF";

        i.setStatutInscription(codeReferenceRepository
                .findByRefDomaineAndRefAbrev(STATUT_DOMAINE, nouveauStatut)
                .orElseThrow(() -> new EntityNotFoundException("Statut '" + nouveauStatut + "' non trouvé")));

        return InscriptionMapper.toDTO(inscriptionRepository.save(i));
    }

    public InscriptiondetailDTO retirerAbonnement(Integer id) {
        Inscription i = findEntityById(id);
        i.setAbonnement(null);
        return InscriptionMapper.toDTO(inscriptionRepository.save(i));
    }

    private Inscription findEntityById(Integer id) {
        return inscriptionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable : " + id));
    }

    @Transactional
    public InscriptiondetailDTO creerDemande(Integer idPartenaire, DemandeInscriptionDTO request) {
        Utilisateur utilisateur = utilisateurRepository.findById(request.idUtilisateurCible())
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        Partenaire partenaire = partenaireRepository.findById(idPartenaire)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable"));

        Abonnement modele = abonnementRepository.findById(request.idAbonnement())
                .orElseThrow(() -> new EntityNotFoundException("Abonnement introuvable"));

        if (!modele.getPartenaire().getIdPartenaire().equals(idPartenaire)) {
            throw new IllegalArgumentException("Cet abonnement n'appartient pas à ce partenaire");
        }

        String modePartenaire = partenaire.getMode() != null ? partenaire.getMode().getRefAbrev() : "";
        boolean modeAvecPeriode = MODES_A_PERIODE.contains(modePartenaire);

        // Dates appliquées uniquement aux modes à période
        LocalDate debutAbonnement = modeAvecPeriode 
                ? (request.dateDebut() != null ? request.dateDebut() : modele.getDateDebut()) 
                : null;
        LocalDate finAbonnement = modeAvecPeriode 
                ? (request.dateFin() != null ? request.dateFin() : modele.getDateFin()) 
                : null;

        // CORRECTION - Mode ABONNEMENT : la durée fixée dans le TypeAbonnement (dureeJours) doit être
        // strictement respectée, même si l'utilisateur choisit sa propre date de début.
        if ("ABONNEMENT".equals(modePartenaire)) {
            if (debutAbonnement == null || finAbonnement == null) {
                throw new IllegalArgumentException("Les dates de début et de fin sont obligatoires.");
            }
            Integer dureeJours = modele.getTypeAbonnement() != null
                    ? modele.getTypeAbonnement().getDureeJours() : null;
            if (dureeJours != null && dureeJours > 0) {
                LocalDate finAttendue = debutAbonnement.plusDays(dureeJours);
                if (!finAbonnement.equals(finAttendue)) {
                    throw new IllegalArgumentException(
                            "La durée de ce type d'abonnement est fixée à " + dureeJours
                            + " jour(s) : pour une date de début du " + debutAbonnement
                            + ", la date de fin doit être exactement le " + finAttendue + ".");
                }
            }
        }

        Inscription inscription = inscriptionRepository
                .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
                        utilisateur.getIdUtilisateur(), partenaire.getIdPartenaire())
                .orElseGet(Inscription::new);

        // CORRECTION - Vérification qu'un abonnement bloquant n'existe pas déjà, pour TOUS les modes
        // (avant, seuls les modes à période étaient contrôlés ; ACCES_CONTINU et CARNET_CREDITS
        // n'avaient aucune vérification et pouvaient être réinscrits sans erreur).
        Abonnement abonnementActuel = inscription.getAbonnement();
        if (abonnementActuel != null) {
            String statutActuel = abonnementActuel.getStatutAbonnement() != null
                    ? abonnementActuel.getStatutAbonnement().getRefAbrev()
                    : null;

            // Sans statut (ACCES_CONTINU / CARNET_CREDITS) : bloquant tant que l'abonnement existe
            boolean bloquant = (statutActuel == null) || !STATUTS_NON_BLOQUANTS.contains(statutActuel);

            if (bloquant) {
                if (modeAvecPeriode) {
                    // Modes à période : on autorise une nouvelle période si elle ne chevauche pas
                    boolean aDesDates = debutAbonnement != null && finAbonnement != null
                            && abonnementActuel.getDateDebut() != null && abonnementActuel.getDateFin() != null;

                    boolean chevauche = aDesDates
                            && debutAbonnement.isBefore(abonnementActuel.getDateFin())
                            && finAbonnement.isAfter(abonnementActuel.getDateDebut());

                    if (chevauche) {
                        throw new IllegalStateException(
                                "Cet utilisateur a déjà un abonnement " + statutActuel
                                + " chez vous du " + abonnementActuel.getDateDebut()
                                + " au " + abonnementActuel.getDateFin()
                                + ". Attendez son expiration ou choisissez une période qui ne chevauche pas.");
                    }
                } else {
                    // ACCES_CONTINU / CARNET_CREDITS : pas de notion de période -> blocage simple
                    throw new IllegalStateException("Cet utilisateur a déjà un abonnement en cours chez vous.");
                }
            }
        }

        // Pour un mode avec période, l'abonnement créé passe par l'état EN_ATTENTE.
        // En Accès continu / Crédit, il est créé sans statut d'expiration (null).
        CodeReference statutAbonnementClonie = modeAvecPeriode
                ? codeReferenceRepository.findByRefDomaineAndRefAbrev("STATUT_ABONNEMENT", "EN_ATTENTE")
                    .orElseThrow(() -> new EntityNotFoundException("Statut EN_ATTENTE introuvable"))
                : null;

        // Cloner l'abonnement modèle pour le membre
        Abonnement abonnement = new Abonnement();
        abonnement.setPartenaire(partenaire);
        abonnement.setTypeAbonnement(modele.getTypeAbonnement());
        abonnement.setTitre(modeAvecPeriode ? modele.getTitre() : null);
        abonnement.setDateDebut(debutAbonnement);
        abonnement.setDateFin(finAbonnement);
        abonnement.setPrix(modele.getPrix());
        abonnement.setDescription(modele.getDescription());
        abonnement.setNbUtilisationsMax("CARNET_CREDITS".equals(modePartenaire) ? modele.getNbUtilisationsMax() : null);
        abonnement.setStatutAbonnement(statutAbonnementClonie);
        abonnement.setEstModele(false); 
        abonnement = abonnementRepository.save(abonnement);

        if (inscription.getIdInscription() == null) {
            CodeReference statutActifInscription = codeReferenceRepository
                    .findByRefDomaineAndRefAbrev("STATUT_INSCRIPTION", "ACTIF")
                    .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF (inscription) introuvable"));
            inscription.setUtilisateur(utilisateur);
            inscription.setPartenaire(partenaire);
            inscription.setStatutInscription(statutActifInscription);
        }
        
        inscription.setAbonnement(abonnement);
        inscription = inscriptionRepository.save(inscription);

        return findById(inscription.getIdInscription());
    }

    @Transactional
    public InscriptiondetailDTO accepterDemande(Integer idInscription) {
        Inscription inscription = inscriptionRepository.findById(idInscription)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable"));

        Abonnement abonnement = inscription.getAbonnement();
        String modePartenaire = inscription.getPartenaire().getMode() != null 
                ? inscription.getPartenaire().getMode().getRefAbrev() 
                : "";

        // Pour les modes à période, passe le statut de l'abonnement à ACTIF lors de l'acceptation
        if (abonnement != null && MODES_A_PERIODE.contains(modePartenaire)) {
            CodeReference statutActifAbonnement = codeReferenceRepository
                    .findByRefDomaineAndRefAbrev("STATUT_ABONNEMENT", "ACTIF")
                    .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF (abonnement) introuvable"));
            abonnement.setStatutAbonnement(statutActifAbonnement);
            abonnementRepository.save(abonnement);
        }

        CodeReference statutActifQr = codeReferenceRepository
                .findByRefDomaineAndRefAbrev("STATUT_QR", "ACTIF")
                .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF (QR) introuvable"));

        QrCode qrCode = qrCodeRepository
                .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
                        inscription.getUtilisateur().getIdUtilisateur(),
                        inscription.getPartenaire().getIdPartenaire())
                .orElseGet(QrCode::new);

        qrCode.setUtilisateur(inscription.getUtilisateur());
        qrCode.setPartenaire(inscription.getPartenaire());
        qrCode.setCodeChiffre(genererCodeChiffre());
        qrCode.setEtat(statutActifQr);
        qrCode.setDateGeneration(LocalDateTime.now());
        
        // Date d'expiration du QR si applicable
        if (abonnement != null && abonnement.getDateFin() != null) {
            qrCode.setDateExpiration(abonnement.getDateFin().atStartOfDay());
        } else {
            qrCode.setDateExpiration(null); // Accès continu : illimité
        }
        qrCodeRepository.save(qrCode);

        return findById(inscription.getIdInscription());
    }

    @Transactional
    public InscriptiondetailDTO refuserDemande(Integer idInscription) {
        Inscription inscription = inscriptionRepository.findById(idInscription)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable"));

        Abonnement abonnement = inscription.getAbonnement();
        if (abonnement != null) {
            String modePartenaire = inscription.getPartenaire().getMode() != null 
                    ? inscription.getPartenaire().getMode().getRefAbrev() 
                    : "";

            if (MODES_A_PERIODE.contains(modePartenaire)) {
                CodeReference statutRefuseAbonnement = codeReferenceRepository
                        .findByRefDomaineAndRefAbrev("STATUT_ABONNEMENT", "REFUSE")
                        .orElseThrow(() -> new EntityNotFoundException("Statut REFUSE introuvable"));
                abonnement.setStatutAbonnement(statutRefuseAbonnement);
                abonnementRepository.save(abonnement);
            } else {
                // Pour Accès continu, on supprime directement la liaison si refusé
                abonnementRepository.delete(abonnement);
            }
        }

        inscription.setAbonnement(null);
        return findById(inscriptionRepository.save(inscription).getIdInscription());
    }

    private String genererCodeChiffre() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        for (int i = 0; i < 32; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}