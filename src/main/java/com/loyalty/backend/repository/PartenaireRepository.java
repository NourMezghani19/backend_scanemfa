package com.loyalty.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loyalty.backend.model.Partenaire;

public interface PartenaireRepository extends JpaRepository<Partenaire, Integer> {
    Optional<Partenaire> findByEmailContact(String email);
    boolean existsByEmailContact(String email);
    boolean existsByNomEtablissement(String nomEtablissement);
    // Remplacer "IdNot" par "IdPartenaireNot"
    boolean existsByEmailContactAndIdPartenaireNot(String emailContact, Integer idPartenaire);
    boolean existsByNomEtablissementAndIdPartenaireNot(String nomEtablissement, Integer idPartenaire);
    boolean existsByNumTelephoneAndIdPartenaireNot(String numTelephone, Integer idPartenaire);
    boolean existsByNumTelephone(String numTelephone);
}
