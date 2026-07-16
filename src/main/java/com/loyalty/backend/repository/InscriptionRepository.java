package com.loyalty.backend.repository;

import com.loyalty.backend.model.Inscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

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
}