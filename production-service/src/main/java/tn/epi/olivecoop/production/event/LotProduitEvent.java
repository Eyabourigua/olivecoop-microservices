package tn.epi.olivecoop.production.event;

import java.math.BigDecimal;

/** Événement publié dans RabbitMQ quand un lot d'huile est produit. */
public record LotProduitEvent(
        String codeLot,
        String livraisonReference,
        String agriculteurNom,
        String agriculteurEmail,
        BigDecimal poidsOlivesKg,
        BigDecimal quantiteHuileLitres,
        BigDecimal aciditePourcent,
        BigDecimal rendementPourcent,
        String qualite) {
}
