package com.loyalty.backend.repository;

import com.loyalty.backend.model.SessionPointage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SessionPointageRepository extends JpaRepository<SessionPointage, Integer> {

    // Corrigé : Suppression de 'DateVisite' dans le nom de la méthode
    List<SessionPointage> findByQrCodeIdQrOrderByHeureEntreeDesc(Integer idQr);

    // Si vous avez besoin de récupérer toutes les sessions d'un partenaire :
    List<SessionPointage> findByPartenaireIdPartenaire(Integer idPartenaire);

    // NOTE : La méthode 'findByPartenaireIdPartenaireAndDateVisiteBetween' 
    // doit être supprimée car elle dépend d'une colonne qui n'existe plus.
}