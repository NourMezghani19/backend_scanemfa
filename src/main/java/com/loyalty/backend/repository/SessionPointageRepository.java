package com.loyalty.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loyalty.backend.model.SessionPointage;

public interface SessionPointageRepository extends JpaRepository<SessionPointage, Integer> {
    List<SessionPointage> findByQrCodeIdQrOrderByHorodatageDesc(Integer idQr);
}
