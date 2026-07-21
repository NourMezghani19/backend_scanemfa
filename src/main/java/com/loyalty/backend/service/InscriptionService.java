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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InscriptionService {

    private static final String STATUT_DOMAINE = "STATUT_INSCRIPTION";

    // Statuts d'abonnement qui "libèrent" l'utilisateur : il peut alors
    // recevoir une nouvelle demande de ce partenaire même si les dates
    // se chevauchent avec cet ancien abonnement (il ne compte plus).
    private static final Set<String> STATUTS_NON_BLOQUANTS = Set.of("EXPIRE", "REFUSE");

    private final InscriptionRepository inscriptionRepository;
    private final CodeReferenceRepository codeReferenceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PartenaireRepository partenaireRepository;
    private final AbonnementRepository abonnementRepository;
    private final QrCodeRepository qrCodeRepository;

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

    /**
     * idPartenaire vient du token du partenaire connecté (résolu dans le
     * controller). request.idAbonnement() référence le BLOC catalogue
     * cliqué (GET /api/abonnements/partenaire/{id}/actifs). On CLONE son
     * type/prix/dates dans un NOUVEL abonnement à statut EN_ATTENTE, propre
     * à cette demande — c'est ce statut EN_ATTENTE qui fait apparaître la
     * notification (cloche) côté app Flutter de l'utilisateur.
     *
     * Important : on ne réutilise JAMAIS directement `modele` comme
     * abonnement de l'inscription — sinon plusieurs utilisateurs
     * partageraient la même ligne, et faire évoluer le statut de l'un
     * casserait l'abonnement de l'autre.
     */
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

        Inscription inscription = inscriptionRepository
                .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
                        utilisateur.getIdUtilisateur(), partenaire.getIdPartenaire())
                .orElseGet(Inscription::new);

        // Vérifie que l'utilisateur n'a pas déjà, chez CE partenaire, un
        // abonnement non expiré/refusé dont les dates chevauchent celles
        // du nouveau plan choisi.
        Abonnement abonnementActuel = inscription.getAbonnement();
        if (abonnementActuel != null) {
            String statutActuel = abonnementActuel.getStatutAbonnement() != null
                    ? abonnementActuel.getStatutAbonnement().getRefAbrev()
                    : null;

            boolean chevauche = !STATUTS_NON_BLOQUANTS.contains(statutActuel)
                    && modele.getDateDebut().isBefore(abonnementActuel.getDateFin())
                    && modele.getDateFin().isAfter(abonnementActuel.getDateDebut());

            if (chevauche) {
                throw new IllegalStateException(
                        "Cet utilisateur a déjà un abonnement " + statutActuel
                        + " chez vous du " + abonnementActuel.getDateDebut()
                        + " au " + abonnementActuel.getDateFin()
                        + ". Attendez son expiration ou choisissez une période qui ne chevauche pas.");
            }
        }

        CodeReference statutEnAttenteAbonnement = codeReferenceRepository
                .findByRefDomaineAndRefAbrev("STATUT_ABONNEMENT", "EN_ATTENTE")
                .orElseThrow(() -> new EntityNotFoundException(
                        "Statut EN_ATTENTE introuvable — as-tu exécuté 01_ajout_statuts.sql ?"));

        // Clone du modèle sélectionné : même type, prix, dates — mais
        // statut propre à cette demande (EN_ATTENTE). C'est ce statut qui
        // fait apparaître la demande dans findDemandesEnAttente() côté
        // Flutter (la cloche de notification).
        Abonnement abonnement = new Abonnement();
abonnement.setPartenaire(partenaire);
abonnement.setTypeAbonnement(modele.getTypeAbonnement());
abonnement.setDateDebut(modele.getDateDebut());
abonnement.setDateFin(modele.getDateFin());
abonnement.setPrix(modele.getPrix());
abonnement.setDescription(modele.getDescription());
abonnement.setStatutAbonnement(statutEnAttenteAbonnement);
abonnement.setEstModele(false); // <-- ajouté : ceci est une instance, pas un bloc catalogue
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

    /** Liste des demandes en attente pour l'utilisateur connecté côté app Flutter. */
    public List<DemandeEnAttenteDTO> findDemandesEnAttente(Integer idUtilisateur) {
        return inscriptionRepository
                .findByUtilisateur_IdUtilisateurAndAbonnement_StatutAbonnement_RefAbrev(idUtilisateur, "EN_ATTENTE")
                .stream()
                .map(i -> new DemandeEnAttenteDTO(
                        i.getIdInscription(),
                        i.getPartenaire().getIdPartenaire(),
                        i.getPartenaire().getNomEtablissement(),
                        i.getPartenaire().getLogo(),
                        i.getAbonnement().getTypeAbonnement().getNom(),
                        i.getAbonnement().getDateDebut(),
                        i.getAbonnement().getDateFin(),
                        i.getAbonnement().getPrix()))
                .collect(Collectors.toList());
    }

    /**
     * L'utilisateur accepte la demande : l'abonnement (le clone créé lors
     * de la demande) passe à ACTIF, un QR code est généré/réactivé.
     */
    @Transactional
    public InscriptiondetailDTO accepterDemande(Integer idInscription) {
        Inscription inscription = inscriptionRepository.findById(idInscription)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable"));

        CodeReference statutActifAbonnement = codeReferenceRepository
                .findByRefDomaineAndRefAbrev("STATUT_ABONNEMENT", "ACTIF")
                .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF (abonnement) introuvable"));
        CodeReference statutActifQr = codeReferenceRepository
                .findByRefDomaineAndRefAbrev("STATUT_QR", "ACTIF")
                .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF (QR) introuvable"));

        Abonnement abonnement = inscription.getAbonnement();
        if (abonnement != null) {
            abonnement.setStatutAbonnement(statutActifAbonnement);
            abonnementRepository.save(abonnement);
        }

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
        if (abonnement != null && abonnement.getDateFin() != null) {
            qrCode.setDateExpiration(abonnement.getDateFin().atStartOfDay());
        }
        qrCodeRepository.save(qrCode);

        return findById(inscription.getIdInscription());
    }

    /**
     * L'utilisateur refuse la demande : l'abonnement passe à REFUSE et est
     * détaché de l'inscription.
     */
    @Transactional
    public InscriptiondetailDTO refuserDemande(Integer idInscription) {
        Inscription inscription = inscriptionRepository.findById(idInscription)
                .orElseThrow(() -> new EntityNotFoundException("Inscription introuvable"));

        CodeReference statutRefuseAbonnement = codeReferenceRepository
                .findByRefDomaineAndRefAbrev("STATUT_ABONNEMENT", "REFUSE")
                .orElseThrow(() -> new EntityNotFoundException("Statut REFUSE introuvable"));

        Abonnement abonnement = inscription.getAbonnement();
        if (abonnement != null) {
            abonnement.setStatutAbonnement(statutRefuseAbonnement);
            abonnementRepository.save(abonnement);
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