package com.loyalty.backend.repository;

import com.loyalty.backend.model.SessionPointage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate; 
import java.util.List;

public interface SessionPointageRepository extends JpaRepository<SessionPointage, Integer> {
    
    List<SessionPointage> findByQrCodeIdQrOrderByHeureEntreeDesc(Integer idQr);

    List<SessionPointage> findByPartenaireIdPartenaire(Integer idPartenaire);

    List<SessionPointage> findByPartenaireIdPartenaireAndDateVisiteBetween(
        Integer idPartenaire, LocalDate debut, LocalDate fin);
}