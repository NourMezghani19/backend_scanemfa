package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.dto.ReactivationAbonnementDTO;
import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.mapper.AbonnementMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.Inscription;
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
        return abonnementRepository
                .findByPartenaireIdPartenaireAndDateFinGreaterThanEqualAndStatutAbonnementRefAbrevAndEstModeleTrue(
                        idPartenaire, 
                        LocalDate.now(), 
                        "ACTIF"
                )
                .stream()
                .map(this::synchroniserStatutExpiration)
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
        return !a.getDateFin().isBefore(LocalDate.now());
    }

    public long getJoursRestants(Integer id) {
        Abonnement a = findEntityById(id);
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), a.getDateFin());
    }

    public AbonnementDTO save(AbonnementDTO dto) {
        Abonnement a = new Abonnement();

        a.setPartenaire(partenaireRepository.findById(dto.partenaire().idPartenaire())
                .orElseThrow(() -> new EntityNotFoundException("Partenaire non trouvé")));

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
                null
        );

        // Validation métier (durée exacte + chevauchement)
        AbonnementValidator.validate(dto, typeDto, abonnementsExistants, null);

        // 🛑 VALIDATION DES DATES (Empêche la création avec une date expirée)
        if (dto.dateFin() != null && dto.dateFin().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Impossible de créer un abonnement dont la date de fin est déjà passéee. ");
        }
        if (dto.dateDebut() != null && dto.dateFin() != null && dto.dateFin().isBefore(dto.dateDebut())) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début.");
        }

        a.setDateDebut(dto.dateDebut());
        a.setDateFin(dto.dateFin());
        a.setPrix(dto.prix());
        a.setDescription(dto.description());

        a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, "ACTIF")
                .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF non trouvé")));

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
                null
        );

        // Validation métier (durée exacte + chevauchement)
        AbonnementValidator.validate(dto, typeDto, abonnementsExistants, id);

        a.setDateDebut(dto.dateDebut());
        a.setDateFin(dto.dateFin());
        a.setPrix(dto.prix());
        a.setDescription(dto.description());

        boolean etaitExpire = a.getStatutAbonnement() != null
                && "EXPIRE".equals(a.getStatutAbonnement().getRefAbrev());
        if (etaitExpire && !dto.dateFin().isBefore(LocalDate.now())) {
            a.setStatutAbonnement(codeReferenceRepository.findByRefDomaineAndRefAbrev(STATUT_DOMAINE, "ACTIF")
                    .orElseThrow(() -> new EntityNotFoundException("Statut ACTIF non trouvé")));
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

        if ("ACTIF".equals(refAbrev) && a.getDateFin().isBefore(LocalDate.now())) {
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
    boolean estCatalogueActif = Boolean.TRUE.equals(a.isEstModele())
            && a.getStatutAbonnement() != null
            && "ACTIF".equals(a.getStatutAbonnement().getRefAbrev());

    long nbMembres = estCatalogueActif
            ? inscriptionRepository.countByCloneTypeEtPartenaire(
                  a.getTypeAbonnement().getIdTypeAbonnement(), a.getPartenaire().getIdPartenaire())
              + inscriptionRepository.countByAbonnementIdAbonnement(a.getIdAbonnement())
            : inscriptionRepository.countByAbonnementIdAbonnement(a.getIdAbonnement());

    return AbonnementMapper.toDTO(a, nbMembres);
}
    private Abonnement synchroniserStatutExpiration(Abonnement a) {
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