// repository/SessionPointageRepository.java
package com.loyalty.backend.repository;

import com.loyalty.backend.model.SessionPointage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SessionPointageRepository extends JpaRepository<SessionPointage, Integer> {
    List<SessionPointage> findByQrCodeIdQrOrderByHorodatageDesc(Integer idQr);
    List<SessionPointage> findByPartenaireIdPartenaireAndHorodatageBetween(
            Integer idPartenaire, LocalDateTime debut, LocalDateTime fin);
}