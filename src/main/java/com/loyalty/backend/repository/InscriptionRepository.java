package com.loyalty.backend.repository;

import com.loyalty.backend.model.Inscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Integer> {

    List<Inscription> findByPartenaireIdPartenaire(Integer idPartenaire);

    List<Inscription> findByUtilisateurIdUtilisateur(Integer idUtilisateur);

    long countByAbonnementIdAbonnement(Integer idAbonnement);

    long countByAbonnementIdAbonnementAndStatutInscriptionRefAbrev(Integer idAbonnement, String refAbrev);

    @Query("""
        SELECT i FROM Inscription i
        JOIN i.utilisateur u
        WHERE i.partenaire.idPartenaire = :idPartenaire
        AND (
            :search IS NULL OR :search = '' OR
            LOWER(u.nom) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(u.prenom) LIKE LOWER(CONCAT('%', :search, '%')) OR
            LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        """)
    Page<Inscription> searchByPartenaire(
        @Param("idPartenaire") Integer idPartenaire,
        @Param("search") String search,
        Pageable pageable
    );

    @Query("""
        SELECT COUNT(i) FROM Inscription i
        WHERE i.abonnement.estModele = false
        AND i.abonnement.typeAbonnement.idTypeAbonnement = :idTypeAbonnement
        AND i.abonnement.partenaire.idPartenaire = :idPartenaire
        """)
    long countByCloneTypeEtPartenaire(@Param("idTypeAbonnement") Integer idTypeAbonnement,
                                       @Param("idPartenaire") Integer idPartenaire);

    List<Inscription> findByAbonnementIdAbonnementIn(List<Integer> idsAbonnement);

    /**
     * Détache les inscriptions des abonnements donnés (met id_abonnement à NULL)
     * sans supprimer l'historique d'inscription lui-même.
     */
    @Modifying
    @Query("UPDATE Inscription i SET i.abonnement = NULL WHERE i.abonnement.idAbonnement IN :idsAbonnement")
    void detachAbonnements(@Param("idsAbonnement") List<Integer> idsAbonnement);

    boolean existsByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaireAndAbonnement_StatutAbonnement_RefAbrev(
        Integer idUtilisateur, Integer idPartenaire, String refAbrev);

    Optional<Inscription> findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
        Integer idUtilisateur, Integer idPartenaire);

    List<Inscription> findByUtilisateur_IdUtilisateurAndAbonnement_StatutAbonnement_RefAbrev(
        Integer idUtilisateur, String refAbrev);

    @Query("SELECT COUNT(i) > 0 FROM Inscription i " +
           "WHERE i.utilisateur.idUtilisateur = :idUtilisateur " +
           "AND i.partenaire.idPartenaire = :idPartenaire " +
           "AND i.statutInscription.refAbrev = 'ACTIF' " +
           "AND i.abonnement.dateFin >= CURRENT_DATE")
    boolean existsAbonnementActif(@Param("idUtilisateur") Integer idUtilisateur,
                                 @Param("idPartenaire") Integer idPartenaire);
}