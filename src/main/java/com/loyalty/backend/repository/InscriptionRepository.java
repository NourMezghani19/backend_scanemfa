package com.loyalty.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loyalty.backend.model.Inscription;

public interface InscriptionRepository extends JpaRepository<Inscription, Integer> {}
