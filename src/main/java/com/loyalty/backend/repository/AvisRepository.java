package com.loyalty.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.loyalty.backend.model.Avis;

public interface AvisRepository extends JpaRepository<Avis, Integer> {

    @Query("SELECT a FROM Avis a " +
           "WHERE a.statutAvis.refDomaine = 'STATUT_AVIS' " +
           "AND a.statutAvis.refAbrev = 'PUBLIE' " +
           "ORDER BY a.dateAvis DESC")
    List<Avis> findAvisPublies();

    List<Avis> findByPartenaireIdPartenaireOrderByDateAvisDesc(Integer idPartenaire);

    @Query("SELECT a FROM Avis a JOIN FETCH a.partenaire JOIN FETCH a.statutAvis ORDER BY a.dateAvis DESC")
    List<Avis> findAllWithPartenaire();
}