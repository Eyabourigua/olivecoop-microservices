package tn.epi.olivecoop.livraison.service;

import tn.epi.olivecoop.livraison.dto.LivraisonRequestDTO;
import tn.epi.olivecoop.livraison.dto.LivraisonResponseDTO;
import tn.epi.olivecoop.livraison.entity.StatutLivraison;
import java.util.List;

public interface LivraisonService {
    List<LivraisonResponseDTO> findAll(Long agriculteurId);
    LivraisonResponseDTO findById(Long id);
    LivraisonResponseDTO create(LivraisonRequestDTO dto);
    LivraisonResponseDTO changerStatut(Long id, StatutLivraison statut);
    void delete(Long id);
}