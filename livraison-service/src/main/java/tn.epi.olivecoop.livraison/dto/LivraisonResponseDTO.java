package tn.epi.olivecoop.livraison.dto;

import tn.epi.olivecoop.livraison.client.AgriculteurDTO;
import tn.epi.olivecoop.livraison.entity.StatutLivraison;
import tn.epi.olivecoop.livraison.entity.Variete;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO de sortie, ENRICHI avec l'agriculteur obtenu par OpenFeign. */
public record LivraisonResponseDTO(
        Long id, String reference, LocalDateTime dateLivraison, Variete variete,
        BigDecimal poidsKg, StatutLivraison statut, String observations,
        Long agriculteurId, AgriculteurDTO agriculteur) {
}