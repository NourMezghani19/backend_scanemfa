package com.loyalty.backend.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;

import com.loyalty.backend.dto.UpdatePasswordRequest;
import com.loyalty.backend.dto.UpdateUtilisateurRequest;
import com.loyalty.backend.dto.UtilisateurDTO;
import com.loyalty.backend.dto.VerificationEmailDTO;
import com.loyalty.backend.exception.FieldValidationException;
import com.loyalty.backend.mapper.UtilisateurMapper;
import com.loyalty.backend.model.Abonnement;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Inscription;
import com.loyalty.backend.model.Utilisateur;
import com.loyalty.backend.repository.CodeReferenceRepository;
import com.loyalty.backend.repository.InscriptionRepository;
import com.loyalty.backend.repository.UtilisateurRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final CodeReferenceRepository codeReferenceRepository;
    private final InscriptionRepository inscriptionRepository;

    public List<UtilisateurDTO> findAll() {
        return utilisateurRepository.findAll()
                .stream()
                .map(UtilisateurMapper::toDTO)
                .toList();
    }

    public UtilisateurDTO findById(Integer id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable : " + id));
        return UtilisateurMapper.toDTO(utilisateur);
    }

    public void delete(Integer id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new EntityNotFoundException("Utilisateur introuvable : " + id);
        }
        utilisateurRepository.deleteById(id);
    }

    public UtilisateurDTO updateInfos(Integer id, UpdateUtilisateurRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable : " + id));

        utilisateurRepository.findByEmail(request.email()).ifPresent(existing -> {
            if (!existing.getIdUtilisateur().equals(id)) {
                throw new IllegalArgumentException("Cet email est déjà utilisé par un autre compte");
            }
        });

        CodeReference genre = codeReferenceRepository.findByRefDomaineAndRefAbrev("GENRE", request.sexe())
                .orElseThrow(() -> new IllegalStateException("Référence de genre introuvable : " + request.sexe()));

        utilisateur.setNom(request.nom());
        utilisateur.setPrenom(request.prenom());
        utilisateur.setEmail(request.email());
        utilisateur.setTelephone(request.telephone());
        utilisateur.setDateNaissance(request.dateNaissance());
        utilisateur.setGenre(genre);

        Utilisateur saved = utilisateurRepository.save(utilisateur);
        return UtilisateurMapper.toDTO(saved);
    }

    public void updatePassword(Integer id, UpdatePasswordRequest request) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable : " + id));

        Map<String, String> errors = new HashMap<>();

        String hashActuel = DigestUtils.sha256Hex(request.motDePasseActuel());
        boolean actuelCorrect = hashActuel.equals(utilisateur.getMotDePasse());
        if (!actuelCorrect) {
            errors.put("motDePasseActuel", "Le mot de passe actuel est incorrect");
        }

        String nouveau = request.nouveauMotDePasse();
        if (nouveau == null || nouveau.length() < 8) {
            errors.put("nouveauMotDePasse", "Le mot de passe doit contenir au moins 8 caractères");
        } else if (actuelCorrect && nouveau.equals(request.motDePasseActuel())) {
            errors.put("nouveauMotDePasse", "Le nouveau mot de passe doit être différent de l'ancien");
        }

        if (nouveau != null && !nouveau.equals(request.confirmMotDePasse())) {
            errors.put("confirmMotDePasse", "Les mots de passe ne correspondent pas");
        }

        if (!errors.isEmpty()) {
            throw new FieldValidationException(errors);
        }

        utilisateur.setMotDePasse(DigestUtils.sha256Hex(nouveau));
        utilisateurRepository.save(utilisateur);
    }

    /**
     * CORRECTION : on vérifie désormais le statut réel de l'ABONNEMENT (statutAbonnement),
     * et non plus le statut de l'INSCRIPTION (statutInscription, qui ne vaut que ACTIF/INACTIF
     * et n'a jamais les valeurs VALIDE/EN_ATTENTE testées auparavant — c'était un bug qui
     * empêchait de détecter correctement un abonnement déjà en cours).
     * Gère aussi les modes sans statut (ACCES_CONTINU / CARNET_CREDITS -> statutAbonnement == null),
     * qui sont considérés "en cours" tant que l'abonnement existe.
     */
    public VerificationEmailDTO verifierEmail(String email, Integer idPartenaire) {
        VerificationEmailDTO dto = new VerificationEmailDTO();

        Optional<Utilisateur> utilisateurOpt = utilisateurRepository.findByEmail(email);
        if (utilisateurOpt.isEmpty()) {
            dto.setExiste(false);
            dto.setMessage("Aucun utilisateur trouvé avec cet email.");
            return dto;
        }

        Utilisateur utilisateur = utilisateurOpt.get();
        dto.setExiste(true);
        dto.setIdUtilisateur(utilisateur.getIdUtilisateur());
        dto.setNomComplet(utilisateur.getPrenom() + " " + utilisateur.getNom());

        // Si vous n'avez pas de gestion de blocage sur l'utilisateur, on fixe bloqué à false
        dto.setBloque(false);

        // Recherche de l'inscription existante pour ce partenaire
        Optional<Inscription> inscriptionOpt = inscriptionRepository
                .findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
                        utilisateur.getIdUtilisateur(),
                        idPartenaire
                );

        boolean aUnAbonnementEnCours = false;

        if (inscriptionOpt.isPresent()) {
            Abonnement abonnement = inscriptionOpt.get().getAbonnement();
            if (abonnement != null) {
                CodeReference statut = abonnement.getStatutAbonnement();
                if (statut == null) {
                    // ACCES_CONTINU / CARNET_CREDITS : pas de statut -> l'abonnement compte
                    // tant qu'il existe (aucune expiration automatique par le temps).
                    aUnAbonnementEnCours = true;
                } else {
                    String abrev = statut.getRefAbrev();
                    boolean statutBloquant = "ACTIF".equals(abrev) || "EN_ATTENTE".equals(abrev);

                    boolean dateValide = abonnement.getDateFin() == null
                            || !abonnement.getDateFin().isBefore(LocalDate.now());

                    aUnAbonnementEnCours = statutBloquant && dateValide;
                }
            }
        }

        if (aUnAbonnementEnCours) {
            dto.setDejaAbonne(true);
            dto.setMessage("Cet utilisateur possède déjà un abonnement actif ou une demande en attente chez vous.");
        } else {
            dto.setDejaAbonne(false);
            dto.setMessage("Utilisateur éligible pour l'inscription.");
        }

        return dto;
    }
}