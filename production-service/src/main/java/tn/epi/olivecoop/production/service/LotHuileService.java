package tn.epi.olivecoop.production.service;

import tn.epi.olivecoop.production.dto.LotHuileRequestDTO;
import tn.epi.olivecoop.production.dto.LotHuileResponseDTO;
import tn.epi.olivecoop.production.entity.QualiteHuile;

import java.util.List;

public interface LotHuileService {
    List<LotHuileResponseDTO> findAll(QualiteHuile qualite);
    LotHuileResponseDTO findById(Long id);
    LotHuileResponseDTO triturer(LotHuileRequestDTO dto);
    void delete(Long id);
}
