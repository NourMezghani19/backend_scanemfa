package com.loyalty.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loyalty.backend.model.Partenaire;

public interface PartenaireRepository extends JpaRepository<Partenaire, Integer> {
    Optional<Partenaire> findByEmailContact(String email);
    boolean existsByEmailContact(String email);
    boolean existsByNomEtablissement(String nomEtablissement);
    boolean existsByNomEtablissementAndIdPartenaireNot(String nomEtablissement, Integer idPartenaire);
}