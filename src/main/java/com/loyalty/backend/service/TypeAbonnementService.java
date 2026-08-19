package com.loyalty.backend.service;

import com.loyalty.backend.dto.TypeAbonnementCreateRequest;
import com.loyalty.backend.dto.TypeAbonnementDTO;
import com.loyalty.backend.dto.TypeAbonnementUpdateRequest;
import com.loyalty.backend.mapper.TypeAbonnementMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.model.TypeAbonnement;
import com.loyalty.backend.repository.AbonnementRepository;
import com.loyalty.backend.repository.InscriptionRepository;
import com.loyalty.backend.repository.PartenaireRepository;
import com.loyalty.backend.repository.TypeAbonnementRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeAbonnementService {

    private final TypeAbonnementRepository typeAbonnementRepository;
    private final AbonnementRepository abonnementRepository;
    private final PartenaireRepository partenaireRepository;
    private final InscriptionRepository inscriptionRepository;

    public List<TypeAbonnementDTO> findAll() {
        return typeAbonnementRepository.findAll()
                .stream()
                .map(this::toDTOWithCount)
                .toList();
    }

    public TypeAbonnementDTO findById(Integer id) {
        TypeAbonnement typeAbonnement = getOrThrow(id);
        return toDTOWithCount(typeAbonnement);
    }

    public List<TypeAbonnementDTO> findByPartenaire(Integer idPartenaire) {
        return typeAbonnementRepository.findByPartenaireIdPartenaire(idPartenaire)
                .stream()
                .map(this::toDTOWithCount)
                .toList();
    }

    public TypeAbonnementDTO create(TypeAbonnementCreateRequest request) {
    Partenaire partenaire = partenaireRepository.findById(request.idPartenaire())
            .orElseThrow(() -> new EntityNotFoundException(
                    "Partenaire introuvable : " + request.idPartenaire()));

    // ---- VALIDATION : Doublon de nom à la création ----
    if (typeAbonnementRepository.existsByNomAndPartenaireIdPartenaire(request.nom(), request.idPartenaire())) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Un type d'abonnement avec le nom '" + request.nom() + "' existe déjà pour ce partenaire."
        );
    }

    TypeAbonnement typeAbonnement = new TypeAbonnement();
    typeAbonnement.setNom(request.nom());
    typeAbonnement.setDureeJours(request.dureeJours()); // <-- AFFECTATION MANQUANTE
    typeAbonnement.setNbfois(request.nbfois());
    typeAbonnement.setPartenaire(partenaire);

    TypeAbonnement saved = typeAbonnementRepository.save(typeAbonnement);
    return toDTOWithCount(saved);
}

    public TypeAbonnementDTO update(Integer id, TypeAbonnementUpdateRequest request) {
        TypeAbonnement typeAbonnement = getOrThrow(id);
        Integer idPartenaire = typeAbonnement.getPartenaire().getIdPartenaire();

        // ---- VALIDATION : Doublon de nom à la modification (exclure l'entité actuelle) ----
        if (typeAbonnementRepository.existsByNomAndPartenaireIdPartenaireAndIdTypeAbonnementNot(request.nom(), idPartenaire, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un autre type d'abonnement avec le nom '" + request.nom() + "' existe déjà."
            );
        }

        typeAbonnement.setNom(request.nom());
        typeAbonnement.setDureeJours(request.dureeJours()); // <-- Pensez à l'ajouter aussi dans l'update
        typeAbonnement.setNbfois(request.nbfois()); // <-- Pensez à l'ajouter aussi dans l'update

        TypeAbonnement saved = typeAbonnementRepository.save(typeAbonnement);
        return toDTOWithCount(saved);
    }

    /**
     * Suppression d'un type d'abonnement.
     * - Si force = false et des abonnements y sont encore liés -> 409 Conflict (le frontend
     *   doit alors proposer la suppression forcée à l'utilisateur).
     * - Si force = true -> supprime aussi tous les abonnements liés avant de supprimer le type.
     */
    @Transactional
    public void delete(Integer id, boolean force) {
        TypeAbonnement typeAbonnement = getOrThrow(id);
        long nombreAbonnements = abonnementRepository.countByTypeAbonnementIdTypeAbonnement(id);

        if (nombreAbonnements > 0 && !force) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce type d'abonnement est lié à " + nombreAbonnements + " abonnement(s). "
                            + "Utilisez force=true pour forcer la suppression."
            );
        }

        if (nombreAbonnements > 0) {
            List<Abonnement> abonnements = abonnementRepository
                    .findByTypeAbonnementIdTypeAbonnement(id);
            List<Integer> idsAbonnement = abonnements.stream()
                    .map(Abonnement::getIdAbonnement)
                    .toList();

            // On détache d'abord les inscriptions liées (id_abonnement -> NULL) pour
            // ne pas violer la contrainte de clé étrangère lors de la suppression
            // des abonnements. L'historique d'inscription est conservé.
            inscriptionRepository.detachAbonnements(idsAbonnement);

            abonnementRepository.deleteByTypeAbonnementIdTypeAbonnement(id);
        }

        typeAbonnementRepository.delete(typeAbonnement);
    }

    private TypeAbonnement getOrThrow(Integer id) {
        return typeAbonnementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Type d'abonnement introuvable : " + id));
    }

    private TypeAbonnementDTO toDTOWithCount(TypeAbonnement typeAbonnement) {
        long nombreAbonnements = abonnementRepository
                .countByTypeAbonnementIdTypeAbonnement(typeAbonnement.getIdTypeAbonnement());
        return TypeAbonnementMapper.toDTO(typeAbonnement, nombreAbonnements);
    }
}