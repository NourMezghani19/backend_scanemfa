package com.loyalty.backend.service;

import com.loyalty.backend.dto.AbonnementDTO;
import com.loyalty.backend.mapper.AbonnementMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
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

    public AbonnementDTO findById(Integer id) {
        Abonnement a = synchroniserStatutExpiration(findEntityById(id));
        return toDtoAvecCompteur(a);
    }

    public List<AbonnementDTO> findByUtilisateur(Integer idUtilisateur) {
        List<Integer> idsPartenaire = inscriptionRepository
                .findByUtilisateurIdUtilisateur(idUtilisateur)
                .stream()
                .filter(inscription -> {
                    var statut = inscription.getStatutInscription();
                    if (statut == null) return false;
                    String valeur = statut.getRefValeur() != null ? statut.getRefValeur().toLowerCase() : "";
                    String abrev = statut.getRefAbrev() != null ? statut.getRefAbrev().toLowerCase() : "";
                    return valeur.equals("actif") || abrev.equals("a");
                })
                .map(inscription -> inscription.getPartenaire().getIdPartenaire())
                .distinct()
                .toList();

        if (idsPartenaire.isEmpty()) {
            return List.of();
        }
        return abonnementRepository.findByPartenaireIdPartenaireIn(idsPartenaire)
                .stream()
                .map(this::toDtoAvecCompteur)
                .toList();
    }

    // Renvoie TOUS les abonnements du partenaire, quel que soit leur statut
    // (actif, suspendu, expiré) — le tri/filtrage par statut se fait côté front.
    public List<AbonnementDTO> findByPartenaire(Integer idPartenaire) {
        return abonnementRepository.findByPartenaireIdPartenaire(idPartenaire)
                .stream()
                .map(this::synchroniserStatutExpiration)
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
    var type = typeAbonnementRepository.findById(dto.typeAbonnement().idTypeAbonnement())
            .orElseThrow(() -> new EntityNotFoundException("Type abonnement non trouvé"));
    a.setTypeAbonnement(type);

    // Tous les abonnements du même partenaire, pour détecter un doublon sur ce type
    List<Abonnement> abonnementsExistants =
            abonnementRepository.findByPartenaireIdPartenaire(dto.partenaire().idPartenaire());

    AbonnementValidator.validate(dto, type, abonnementsExistants, null);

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
    var type = a.getTypeAbonnement();

    if (dto.typeAbonnement() != null && dto.typeAbonnement().idTypeAbonnement() != null) {
        type = typeAbonnementRepository.findById(dto.typeAbonnement().idTypeAbonnement())
                .orElseThrow(() -> new EntityNotFoundException("Type abonnement non trouvé"));
        a.setTypeAbonnement(type);
    }

    List<Abonnement> abonnementsExistants =
            abonnementRepository.findByPartenaireIdPartenaire(a.getPartenaire().getIdPartenaire());

    // idAbonnementEnEdition = id -> exclut cet abonnement lui-même du contrôle de doublon
    AbonnementValidator.validate(dto, type, abonnementsExistants, id);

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

    // Bascule Activer/Désactiver — jamais bloqué par le nombre de membres,
    // c'est justement l'action prévue pour couper/rendre l'accès.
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

    // Suppression bloquée si des membres sont encore rattachés à cet abonnement.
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

    private AbonnementDTO toDtoAvecCompteur(Abonnement a) {
        long nbMembres = inscriptionRepository.countByAbonnementIdAbonnement(a.getIdAbonnement());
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