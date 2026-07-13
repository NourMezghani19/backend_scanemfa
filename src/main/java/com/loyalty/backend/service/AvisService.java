package com.loyalty.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.loyalty.backend.dto.AvisCreateRequest;
import com.loyalty.backend.dto.AvisDTO;
import com.loyalty.backend.dto.AvisPartenaireDTO;
import com.loyalty.backend.dto.AvisUpdateRequest;
import com.loyalty.backend.exception.AvisAccessDeniedException;
import com.loyalty.backend.mapper.AvisMapper;
import com.loyalty.backend.model.Avis;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.AvisRepository;
import com.loyalty.backend.repository.CodeReferenceRepository;
import com.loyalty.backend.repository.PartenaireRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import com.loyalty.backend.dto.AvisAdminDTO;

@Service
@RequiredArgsConstructor
public class AvisService {

    private static final String DOMAINE_STATUT_AVIS = "STATUT_AVIS";
    private static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
    private static final String STATUT_PUBLIE = "PUBLIE";
    private static final String STATUT_REFUSE = "REFUSE";

    private final AvisRepository avisRepository;
    private final PartenaireRepository partenaireRepository;
    private final CodeReferenceRepository codeReferenceRepository;

    public List<AvisDTO> findAvisPublies() {
        return avisRepository.findAvisPublies()
                .stream()
                .map(AvisMapper::toDTO)
                .toList();
    }

    public List<AvisPartenaireDTO> findByPartenaire(Integer idPartenaire) {
        return avisRepository.findByPartenaireIdPartenaireOrderByDateAvisDesc(idPartenaire)
                .stream()
                .map(AvisMapper::toPartenaireDTO)
                .toList();
    }

    public List<AvisAdminDTO> findAllForAdmin() {
    return avisRepository.findAllWithPartenaire()
            .stream()
            .map(AvisMapper::toAdminDTO)
            .toList();
}

public AvisAdminDTO publier(Integer idAvis) {
    return changerStatut(idAvis, STATUT_PUBLIE);
}

public AvisAdminDTO refuser(Integer idAvis) {
    return changerStatut(idAvis, STATUT_REFUSE);
}

private AvisAdminDTO changerStatut(Integer idAvis, String abrev) {
    Avis avis = findEntityById(idAvis);
    avis.setStatutAvis(getStatut(abrev));
    return AvisMapper.toAdminDTO(avisRepository.save(avis));
}

    public void deleteAsAdmin(Integer idAvis) {
        Avis avis = findEntityById(idAvis);
        avisRepository.delete(avis);
    }

    public AvisPartenaireDTO create(Integer idPartenaire, AvisCreateRequest request) {
        validerNote(request.getNote());
        validerCommentaire(request.getCommentaire());

        Partenaire partenaire = partenaireRepository.findById(idPartenaire)
                .orElseThrow(() -> new EntityNotFoundException("Partenaire introuvable : " + idPartenaire));

        Avis avis = new Avis();
        avis.setPartenaire(partenaire);
        avis.setNote(request.getNote().byteValue());
        avis.setCommentaire(request.getCommentaire());
        avis.setStatutAvis(getStatut(STATUT_EN_ATTENTE));

        return AvisMapper.toPartenaireDTO(avisRepository.save(avis));
    }

    public AvisPartenaireDTO update(Integer idAvis, Integer idPartenaire, AvisUpdateRequest request) {
        Avis avis = findEntityById(idAvis);
        verifierOwnership(avis, idPartenaire);
        verifierModifiable(avis);

        validerNote(request.getNote());
        validerCommentaire(request.getCommentaire());

        avis.setNote(request.getNote().byteValue());
        avis.setCommentaire(request.getCommentaire());

        return AvisMapper.toPartenaireDTO(avisRepository.save(avis));
    }

    public void delete(Integer idAvis, Integer idPartenaire) {
        Avis avis = findEntityById(idAvis);
        verifierOwnership(avis, idPartenaire);
        verifierModifiable(avis);
        avisRepository.delete(avis);
    }

    private Avis findEntityById(Integer idAvis) {
        return avisRepository.findById(idAvis)
                .orElseThrow(() -> new EntityNotFoundException("Avis introuvable : " + idAvis));
    }

    private void verifierOwnership(Avis avis, Integer idPartenaire) {
        if (!avis.getPartenaire().getIdPartenaire().equals(idPartenaire)) {
            throw new AvisAccessDeniedException("Cet avis n'appartient pas à ce partenaire");
        }
    }

    private void verifierModifiable(Avis avis) {
        if (!STATUT_EN_ATTENTE.equals(avis.getStatutAvis().getRefAbrev())) {
            throw new AvisAccessDeniedException("Seul un avis en attente peut être modifié ou supprimé");
        }
    }

    private void validerNote(Integer note) {
        if (note == null || note < 1 || note > 5) {
            throw new IllegalArgumentException("La note doit être comprise entre 1 et 5");
        }
    }

    private void validerCommentaire(String commentaire) {
        if (commentaire == null || commentaire.isBlank()) {
            throw new IllegalArgumentException("Le commentaire ne peut pas être vide");
        }
    }

    private CodeReference getStatut(String abrev) {
        return codeReferenceRepository.findByRefDomaineAndRefAbrev(DOMAINE_STATUT_AVIS, abrev)
                .orElseThrow(() -> new EntityNotFoundException("Statut avis introuvable : " + abrev));
    }
}