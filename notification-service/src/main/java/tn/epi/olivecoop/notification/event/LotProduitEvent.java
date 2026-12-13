package tn.epi.olivecoop.notification.event;

import java.math.BigDecimal;

/** Copie, côté consommateur, de l'événement publié par production-service. */
public record LotProduitEvent(String codeLot, String livraisonReference, String agriculteurNom,
                              String agriculteurEmail, BigDecimal poidsOlivesKg, BigDecimal quantiteHuileLitres,
                              BigDecimal aciditePourcent, BigDecimal rendementPourcent, String qualite) {
}
