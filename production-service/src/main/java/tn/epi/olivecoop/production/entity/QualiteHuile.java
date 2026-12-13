package tn.epi.olivecoop.production.entity;

import java.math.BigDecimal;

/**
 * Catégories commerciales de l'huile d'olive selon son taux d'acidité libre
 * (normes du Conseil Oléicole International).
 */
public enum QualiteHuile {
    EXTRA_VIERGE, VIERGE, COURANTE, LAMPANTE;

    /** Règle métier : la qualité est déduite automatiquement de l'acidité mesurée. */
    public static QualiteHuile depuisAcidite(BigDecimal acidite) {
        if (acidite.compareTo(new BigDecimal("0.8")) <= 0) return EXTRA_VIERGE;
        if (acidite.compareTo(new BigDecimal("2.0")) <= 0) return VIERGE;
        if (acidite.compareTo(new BigDecimal("3.3")) <= 0) return COURANTE;
        return LAMPANTE; // impropre à la consommation en l'état
    }
}
