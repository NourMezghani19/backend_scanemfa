package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.dto.ReactivationAbonnementDTO;
import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.mapper.AbonnementMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AbonnementService {
    private static final String STATUT_DOMAINE = "STATUT_ABONNEMENT";
    private static final Set<String> STATUTS_MODIFIABLES_MANUELLEMENT = Set.of("ACTIF", "SUSPENDU");
    // Modes où dateDebut/dateFin/heures/titre ont un sens (tous sauf Accès continu et Carnet/crédits)
    private static final Set<String> MODES_A_PERIODE =
            Set.of("BILLET_UNIQUE", "HORODATE", "ABONNEMENT");

    private final AbonnementRepository abonnementRepository;
    private final PartenaireRepository partenaireRepository;
    private final TypeAbonnementRepository typeAbonnementRepository;
    private final CodeReferenceRepository codeReferenceRepository;
    private final InscriptionRepository inscriptionRepository;

    public List<AbonnementDTO> findAll() {
        return abonnementRepository.findAll()
                .stream()
                .map(this::synchroniserStatutExpiration)
                .map(this::toDtoAvecCompteur)
                .toList();
    }

    public List<AbonnementDTO> findActifsByPartenaire(Integer idPartenaire) {
    return abonnementRepository.findByPartenaireIdPartenaireAndEstModeleTrue(idPartenaire)
            .stream()
            .map(this::synchroniserStatutExpiration)
            .filter(a -> {
                // Les modes sans statut (Accès continu / Crédit) sont toujours valides
                if (a.getStatutAbonnement() == null) {
                    return true;
                }
                // Les modes à période doivent être ACTIF et non expirés dans le temps
                boolean estActif = "ACTIF".equals(a.getStatutAbonnement().getRefAbrev());
                boolean nonExpire = a.getDateFin() == null || !a.getDateFin().isBefore(LocalDate.now());
                return estActif && nonExpire;
            })
            .map(this::toDtoAvecCompteur)
            .toList();
}

    public AbonnementDTO findById(Integer id) {
        Abonnement a = synchroniserStatutExpiration(findEntityById(id));
        return toDtoAvecCompteur(a);
    }

    public List<AbonnementDTO> findByUtilisateur(Integer idUtilisateur) {
        return inscriptionRepository.findByUtilisateurIdUtilisateur(idUtilisateur)
                .stream()
                .filter(inscription -> {
                    var statut = inscription.getStatutInscription();
                    if (statut == null) return false;
                    String valeur = statut.getRefValeur() != null ? statut.getRefValeur().toLowerCase() : "";
                    String abrev = statut.getRefAbrev() != null ? statut.getRefAbrev().toLowerCase() : "";
                    return valeur.equals("actif") || abrev.equals("a");
                })
                .map(Inscription::getAbonnement)
                .filter(Objects::nonNull)
                .map(this::toDtoAvecCompteur)
                .toList();
    }

    public boolean verifierValidite(Integer id) {
        Abonnement a = findEntityById(id);
        // Sans date de fin (Billet unique / Carnet), la validité n'est pas liée au temps
        if (a.getDateFin() == null) return true;
        return !a.getDateFin().isBefore(LocalDate.now());
    }

    public long getJoursRestants(Integer id) {
        Abonnement a = findEntityById(id);
        if (a.getDateFin() == null) return -1; // non applicable pour ce mode
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), a.getDateFin());
    }

    public AbonnementDTO save(AbonnementDTO dto) {
        Abonnement a = new Abonnement();

        Partenaire partenaire = partenaireRepository.findById(dto.partenaire().idPartenaire())
                .orElseThrow(() -> new EntityNotFoundException("Partenaire non trouvé"));
        a.setPartenaire(partenaire);

        var typeEntity = typeAbonnementRepository.findById(dto.typeAbonnement().idTypeAbonnement())
                .orElseThrow(() -> new EntityNotFoundException("Type abonnement non trouvé"));
        a.setTypeAbonnement(typeEntity);

        List<Abonnement> abonnementsExistants =
                abonnementRepository.findByPartenaireIdPartenaireAndTypeAbonnementIdTypeAbonnement(
                        dto.partenaire().idPartenaire(),
                        typeEntity.getIdTypeAbonnement()
                );

        TypeAbonnementDTO typeDto = new TypeAbonnementDTO(
                typeEntity.getIdTypeAbonnement(),
                null,
                typeEntity.getNom(),
                typeEntity.getDureeJours(),
                typeEntity.getNbfois(),
                null
        );

        String modePartenaire = partenaire.getMode().getRefAbrev();

        // Validation métier adaptée au mode (dates+chevauchement, ou crédits, ou rien de plus)
        AbonnementValidator.validate(dto, typeDto, abonnementsExistants, null, modePartenaire);

        boolean modeAvecPeriode = MODES_A_PERIODE.contains(modePartenaire);
        a.setTitre(modeAvecPeriode ? dto.titre() : null);
        a.setDateDebut(modeAvecPeriode ? dto.dateDebut() : null);
        a.setDateFin(modeAvecPeriode ? dto.dateFin() : null);
        a.setHeureDebut(modeAvecPeriode ? dto.heureDebut() : null);
        a.setHeureFin(modeAvecPeriode ? dto.heureFin() : null);
        a.setNbUtilisationsMax("CARNET_CREDITS".equals(modePartenaire) ? dto.nbUtilisationsMax() : null);
        a.setPrix(dto.prix());
        a.setDescription(dto.description());

        a.setStatutAbonnement(modeAvecPeriode
                ? codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, "ACTIF")
                        .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF non trouvé"))
                : null);

        Abonnement saved = abonnementRepository.save(a);
        return AbonnementMapper.toDTO(saved, 0L);
    }

    public AbonnementDTO update(Integer id, AbonnementDTO dto) {
        Abonnement a = findEntityById(id);
        var typeEntity = a.getTypeAbonnement();

        if (dto.typeAbonnement() != null && dto.typeAbonnement().idTypeAbonnement() != null) {
            typeEntity = typeAbonnementRepository.findById(dto.typeAbonnement().idTypeAbonnement())
                    .orElseThrow(() -> new EntityNotFoundException("Type abonnement non trouvé"));
            a.setTypeAbonnement(typeEntity);
        }

        List<Abonnement> abonnementsExistants =
                abonnementRepository.findByPartenaireIdPartenaireAndTypeAbonnementIdTypeAbonnement(
                        a.getPartenaire().getIdPartenaire(),
                        typeEntity.getIdTypeAbonnement()
                );

        TypeAbonnementDTO typeDto = new TypeAbonnementDTO(
                typeEntity.getIdTypeAbonnement(),
                null,
                typeEntity.getNom(),
                typeEntity.getDureeJours(),
                typeEntity.getNbfois(),
                null
        );

        String modePartenaire = a.getPartenaire().getMode().getRefAbrev();

        AbonnementValidator.validate(dto, typeDto, abonnementsExistants, id, modePartenaire);

        boolean modeAvecPeriode = MODES_A_PERIODE.contains(modePartenaire);
        a.setTitre(modeAvecPeriode ? dto.titre() : null);
        a.setDateDebut(modeAvecPeriode ? dto.dateDebut() : null);
        a.setDateFin(modeAvecPeriode ? dto.dateFin() : null);
        a.setHeureDebut(modeAvecPeriode ? dto.heureDebut() : null);
        a.setHeureFin(modeAvecPeriode ? dto.heureFin() : null);
        a.setNbUtilisationsMax("CARNET_CREDITS".equals(modePartenaire) ? dto.nbUtilisationsMax() : null);
        a.setPrix(dto.prix());
        a.setDescription(dto.description());

        if (!modeAvecPeriode) {
            // Le mode ne gère pas de statut (Accès continu) : la notion Actif/Expiré ne s'applique pas.
            a.setStatutAbonnement(null);
        } else if (a.getStatutAbonnement() == null) {
            // Cas où l'abonnement n'avait pas encore de statut (ex: mode changé depuis Accès continu).
            a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, "ACTIF")
                    .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF non trouvé")));
        } else {
            boolean etaitExpire = "EXPIRE".equals(a.getStatutAbonnement().getRefAbrev());
            // La réactivation automatique par date ne concerne que les modes à période
            if (etaitExpire && !a.getDateFin().isBefore(LocalDate.now())) {
                a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, "ACTIF")
                        .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF non trouvé")));
            }
        }

        Abonnement saved = abonnementRepository.save(a);
        return toDtoAvecCompteur(saved);
    }

    public AbonnementDTO changerStatut(Integer id, String refAbrev) {
        if (!STATUTS_MODIFIABLES_MANUELLEMENT.contains(refAbrev)) {
            throw new IllegalArgumentException(
                    "Le statut '" + refAbrev + "' est automatique et ne peut pas être défini manuellement.");
        }

        Abonnement a = findEntityById(id);

        if (a.getStatutAbonnement() == null && !MODES_A_PERIODE.contains(a.getPartenaire().getMode().getRefAbrev())) {
            throw new IllegalStateException(
                    "Ce partenaire est en mode Accès continu : la notion de statut Actif/Expiré ne s'applique pas.");
        }

        if ("ACTIF".equals(refAbrev) && a.getDateFin() != null && a.getDateFin().isBefore(LocalDate.now())) {
            throw new IllegalStateException(
                    "Impossible d'activer un abonnement expiré. Modifiez d'abord sa date de fin.");
        }

        a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, refAbrev)
                .orElseThrow(() -> new EntityNotFoundException("Statut '" + refAbrev + "' non trouvé")));

        Abonnement saved = abonnementRepository.save(a);
        return toDtoAvecCompteur(saved);
    }

    public void delete(Integer id) {
        Abonnement a = findEntityById(id);

        long nbMembresInscrits = inscriptionRepository.countByAbonnementIdAbonnement(id);
        if (nbMembresInscrits > 0) {
            throw new IllegalStateException(
                    "Impossible de supprimer : " + nbMembresInscrits +
                    " membre(s) sont inscrits à cet abonnement. Suspendez-le à la place pour bloquer l'accès sans perdre les données.");
        }

        abonnementRepository.delete(a);
    }

    public AbonnementDTO reactiver(Integer id, ReactivationAbonnementDTO request) {
        Abonnement a = findEntityById(id);

        boolean estSuspendu = a.getStatutAbonnement() != null
                && "SUSPENDU".equals(a.getStatutAbonnement().getRefAbrev());
        if (!estSuspendu) {
            throw new IllegalStateException(
                    "Seul un abonnement SUSPENDU peut être réactivé via cette action.");
        }

        String modePartenaire = a.getPartenaire().getMode().getRefAbrev();
        if (!MODES_A_PERIODE.contains(modePartenaire)) {
            throw new IllegalStateException(
                    "La réactivation par dates ne s'applique pas au mode " + modePartenaire + ".");
        }

        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début.");
        }
        if (request.dateFin().isBefore(LocalDate.now())) {
            throw new IllegalStateException("La nouvelle date de fin doit être dans le futur.");
        }

        a.setDateDebut(request.dateDebut());
        a.setDateFin(request.dateFin());
        a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, "ACTIF")
                .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF non trouvé")));

        Abonnement saved = abonnementRepository.save(a);
        return toDtoAvecCompteur(saved);
    }

    public List<AbonnementDTO> findByPartenaire(Integer idPartenaire) {
        return abonnementRepository.findByPartenaireIdPartenaireAndEstModeleTrue(idPartenaire)
                .stream()
                .map(this::synchroniserStatutExpiration)
                .map(this::toDtoAvecCompteur)
                .toList();
    }

    private AbonnementDTO toDtoAvecCompteur(Abonnement a) {
        // Accès continu n'a pas de statutAbonnement (null) : il est considéré actif en permanence.
        boolean estCatalogueActif = Boolean.TRUE.equals(a.isEstModele())
                && (a.getStatutAbonnement() == null
                    || "ACTIF".equals(a.getStatutAbonnement().getRefAbrev()));

        long nbMembres = estCatalogueActif
                ? inscriptionRepository.countByCloneTypeEtPartenaire(
                      a.getTypeAbonnement().getIdTypeAbonnement(), a.getPartenaire().getIdPartenaire())
                  + inscriptionRepository.countByAbonnementIdAbonnement(a.getIdAbonnement())
                : inscriptionRepository.countByAbonnementIdAbonnement(a.getIdAbonnement());

        return AbonnementMapper.toDTO(a, nbMembres);
    }

    private Abonnement synchroniserStatutExpiration(Abonnement a) {
        // Sans date de fin (Billet unique / Carnet), pas d'expiration automatique par le temps
        if (a.getDateFin() == null) return a;

        boolean stockeCommeExpire = a.getStatutAbonnement() != null
                && "EXPIRE".equals(a.getStatutAbonnement().getRefAbrev());
        boolean depasse = a.getDateFin().isBefore(LocalDate.now());

        if (depasse && !stockeCommeExpire) {
            a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, "EXPIRE")
                    .orElseThrow(() -> new EntityNotFoundException("Statut EXPIRE non trouvé")));
            return abonnementRepository.save(a);
        }
        return a;
    }

    private Abonnement findEntityById(Integer id) {
        return abonnementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Abonnement introuvable : " + id));
    }
    
}