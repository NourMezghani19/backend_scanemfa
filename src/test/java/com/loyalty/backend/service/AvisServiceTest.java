package com.loyalty.backend.service;

import com.loyalty.backend.dto.AvisCreateRequest;
import com.loyalty.backend.dto.AvisPartenaireDTO;
import com.loyalty.backend.dto.AvisUpdateRequest;
import com.loyalty.backend.exception.AvisAccessDeniedException;
import com.loyalty.backend.model.Avis;
import com.loyalty.backend.model.CodeReference;
import com.loyalty.backend.model.Partenaire;
import com.loyalty.backend.repository.AvisRepository;
import com.loyalty.backend.repository.CodeReferenceRepository;
import com.loyalty.backend.repository.PartenaireRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires de AvisService : on simule (mock) les repositories pour ne
 * tester QUE la logique métier du service, sans base de données réelle.
 */
@ExtendWith(MockitoExtension.class)
class AvisServiceTest {

    @Mock
    private AvisRepository avisRepository;

    @Mock
    private PartenaireRepository partenaireRepository;

    @Mock
    private CodeReferenceRepository codeReferenceRepository;

    @InjectMocks
    private AvisService avisService;

    private Partenaire partenaire;
    private CodeReference statutEnAttente;
    private CodeReference statutPublie;

    @BeforeEach
    void setUp() {
        partenaire = new Partenaire();
        partenaire.setIdPartenaire(1);

        statutEnAttente = new CodeReference();
        statutEnAttente.setRefDomaine("STATUT_AVIS");
        statutEnAttente.setRefAbrev("EN_ATTENTE");

        statutPublie = new CodeReference();
        statutPublie.setRefDomaine("STATUT_AVIS");
        statutPublie.setRefAbrev("PUBLIE");
    }

    // ---------- create() ----------

    @Test
    void create_avecNoteEtCommentaireValides_creeUnAvisEnAttente() {
        AvisCreateRequest request = new AvisCreateRequest();
        request.setNote(5);
        request.setCommentaire("Super partenaire !");

        when(partenaireRepository.findById(1)).thenReturn(Optional.of(partenaire));
        when(codeReferenceRepository.findByRefDomaineAndRefAbrev("STATUT_AVIS", "EN_ATTENTE"))
                .thenReturn(Optional.of(statutEnAttente));
        when(avisRepository.save(any(Avis.class))).thenAnswer(inv -> inv.getArgument(0));

        AvisPartenaireDTO resultat = avisService.create(1, request);

        assertThat(resultat).isNotNull();
        verify(avisRepository).save(argThat(avis ->
                avis.getNote() == 5
                        && avis.getCommentaire().equals("Super partenaire !")
                        && avis.getStatutAvis().getRefAbrev().equals("EN_ATTENTE")
        ));
    }

    @Test
    void create_avecNoteHorsBornes_lanceIllegalArgumentException() {
        AvisCreateRequest request = new AvisCreateRequest();
        request.setNote(6);
        request.setCommentaire("Commentaire valide");

        assertThatThrownBy(() -> avisService.create(1, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("entre 1 et 5");

        verifyNoInteractions(avisRepository);
    }

    @Test
    void create_avecCommentaireVide_lanceIllegalArgumentException() {
        AvisCreateRequest request = new AvisCreateRequest();
        request.setNote(4);
        request.setCommentaire("   ");

        assertThatThrownBy(() -> avisService.create(1, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("commentaire");
    }

    @Test
    void create_avecPartenaireInexistant_lanceEntityNotFoundException() {
        AvisCreateRequest request = new AvisCreateRequest();
        request.setNote(4);
        request.setCommentaire("Commentaire valide");

        when(partenaireRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> avisService.create(99, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // ---------- update() ----------

    @Test
    void update_parLePartenaireProprietaireEtEnAttente_metAJourLavis() {
        Avis avisExistant = new Avis();
        avisExistant.setIdAvis(10);
        avisExistant.setPartenaire(partenaire);
        avisExistant.setStatutAvis(statutEnAttente);
        avisExistant.setNote((byte) 3);
        avisExistant.setCommentaire("Ancien commentaire");

        AvisUpdateRequest request = new AvisUpdateRequest();
        request.setNote(5);
        request.setCommentaire("Nouveau commentaire");

        when(avisRepository.findById(10)).thenReturn(Optional.of(avisExistant));
        when(avisRepository.save(any(Avis.class))).thenAnswer(inv -> inv.getArgument(0));

        avisService.update(10, 1, request);

        assertThat(avisExistant.getNote()).isEqualTo((byte) 5);
        assertThat(avisExistant.getCommentaire()).isEqualTo("Nouveau commentaire");
    }

    @Test
    void update_parUnAutrePartenaire_lanceAvisAccessDeniedException() {
        Avis avisExistant = new Avis();
        avisExistant.setIdAvis(10);
        avisExistant.setPartenaire(partenaire); // appartient au partenaire 1
        avisExistant.setStatutAvis(statutEnAttente);

        AvisUpdateRequest request = new AvisUpdateRequest();
        request.setNote(5);
        request.setCommentaire("Tentative de modification");

        when(avisRepository.findById(10)).thenReturn(Optional.of(avisExistant));

        // Le partenaire 2 essaie de modifier l'avis du partenaire 1
        assertThatThrownBy(() -> avisService.update(10, 2, request))
                .isInstanceOf(AvisAccessDeniedException.class);

        verify(avisRepository, never()).save(any());
    }

    @Test
    void update_avisDejaPublie_lanceAvisAccessDeniedException() {
        Avis avisExistant = new Avis();
        avisExistant.setIdAvis(10);
        avisExistant.setPartenaire(partenaire);
        avisExistant.setStatutAvis(statutPublie); // deja publie, plus modifiable

        AvisUpdateRequest request = new AvisUpdateRequest();
        request.setNote(5);
        request.setCommentaire("Trop tard");

        when(avisRepository.findById(10)).thenReturn(Optional.of(avisExistant));

        assertThatThrownBy(() -> avisService.update(10, 1, request))
                .isInstanceOf(AvisAccessDeniedException.class)
                .hasMessageContaining("en attente");
    }

    // ---------- delete() ----------

    @Test
    void delete_avisEnAttenteDuBonPartenaire_supprimeLavis() {
        Avis avisExistant = new Avis();
        avisExistant.setIdAvis(10);
        avisExistant.setPartenaire(partenaire);
        avisExistant.setStatutAvis(statutEnAttente);

        when(avisRepository.findById(10)).thenReturn(Optional.of(avisExistant));

        avisService.delete(10, 1);

        verify(avisRepository).delete(avisExistant);
    }

    @Test
    void delete_avisInexistant_lanceEntityNotFoundException() {
        when(avisRepository.findById(404)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> avisService.delete(404, 1))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // ---------- publier() / refuser() (admin) ----------

    @Test
    void publier_changeLeStatutEnPublie() {
        Avis avisExistant = new Avis();
        avisExistant.setIdAvis(10);
        avisExistant.setPartenaire(partenaire);
        avisExistant.setStatutAvis(statutEnAttente);
        avisExistant.setNote((byte) 4);
        avisExistant.setCommentaire("Tres bien");

        when(avisRepository.findById(10)).thenReturn(Optional.of(avisExistant));
        when(codeReferenceRepository.findByRefDomaineAndRefAbrev("STATUT_AVIS", "PUBLIE"))
                .thenReturn(Optional.of(statutPublie));
        when(avisRepository.save(any(Avis.class))).thenAnswer(inv -> inv.getArgument(0));

        avisService.publier(10);

        assertThat(avisExistant.getStatutAvis().getRefAbrev()).isEqualTo("PUBLIE");
    }
}