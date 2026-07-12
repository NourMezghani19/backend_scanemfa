package com.loyalty.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.loyalty.backend.dto.UtilisateurDTO;
import com.loyalty.backend.mapper.UtilisateurMapper;
import com.loyalty.backend.model.Utilisateur;
import com.loyalty.backend.repository.UtilisateurRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    public List<UtilisateurDTO> findAll() {
        return utilisateurRepository.findAll()
                .stream()
                .map(UtilisateurMapper::toDTO)
                .toList();
    }

    public UtilisateurDTO findById(Integer id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable : " + id));
        return UtilisateurMapper.toDTO(utilisateur);
    }
    public void delete(Integer id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new EntityNotFoundException("Utilisateur introuvable : " + id);
        }
        utilisateurRepository.deleteById(id);
    }
 

    

}