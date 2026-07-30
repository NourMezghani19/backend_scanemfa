package com.loyalty.backend.repository;

import com.loyalty.backend.model.QrCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QrCodeRepository extends JpaRepository<QrCode, Integer> {
    Optional<QrCode> findByCodeChiffre(String codeChiffre);
    Optional<QrCode> findByUtilisateur_IdUtilisateurAndPartenaire_IdPartenaire(
           Integer idUtilisateur, Integer idPartenaire);
}