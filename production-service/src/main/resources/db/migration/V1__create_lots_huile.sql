-- production_db - V1 : lots d'huile d'olive produits par trituration
CREATE TABLE lots_huile (
    id                    BIGSERIAL PRIMARY KEY,
    code_lot              VARCHAR(20)   NOT NULL UNIQUE,   -- ex : LOT-2026-00001
    livraison_id          BIGINT        NOT NULL UNIQUE,   -- une livraison donne un seul lot (id dans livraison-service)
    livraison_reference   VARCHAR(20)   NOT NULL,
    agriculteur_id        BIGINT        NOT NULL,
    date_trituration      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    poids_olives_kg       NUMERIC(10, 2) NOT NULL,
    quantite_huile_litres NUMERIC(10, 2) NOT NULL CHECK (quantite_huile_litres > 0),
    acidite_pourcent      NUMERIC(4, 2)  NOT NULL CHECK (acidite_pourcent >= 0),
    rendement_pourcent    NUMERIC(5, 2)  NOT NULL,          -- kg d'huile / kg d'olives x 100
    qualite               VARCHAR(20)   NOT NULL            -- EXTRA_VIERGE, VIERGE, COURANTE, LAMPANTE
);
