package com.loyalty.backend.repository;

import com.loyalty.backend.model.SessionPointage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SessionPointageRepository extends JpaRepository<SessionPointage, Integer> {

    List<SessionPointage> findByQrCodeIdQrOrderByHorodatageDesc(Integer idQr);

    List<SessionPointage> findByPartenaireIdPartenaire(Integer idPartenaire);
}