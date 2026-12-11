package tn.epi.olivecoop.agriculteur.service;

import tn.epi.olivecoop.agriculteur.dto.AgriculteurRequestDTO;
import tn.epi.olivecoop.agriculteur.dto.AgriculteurResponseDTO;
import java.util.List;

/** Contrat de la couche Métier : n'expose que des DTO. */
public interface AgriculteurService {
    List<AgriculteurResponseDTO> findAll(String region);
    AgriculteurResponseDTO findById(Long id);
    AgriculteurResponseDTO create(AgriculteurRequestDTO dto);
    AgriculteurResponseDTO update(Long id, AgriculteurRequestDTO dto);
    void delete(Long id);
}