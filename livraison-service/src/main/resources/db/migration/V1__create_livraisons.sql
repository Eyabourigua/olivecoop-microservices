-- livraison_db - V1 : livraisons d'olives au moulin
CREATE TABLE livraisons (
                            id              BIGSERIAL PRIMARY KEY,
                            reference       VARCHAR(20)    NOT NULL UNIQUE,     -- ex : LIV-2026-00001
                            agriculteur_id  BIGINT         NOT NULL,            -- id dans agriculteur-service (autre base : pas de clé étrangère)
                            date_livraison  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            variete         VARCHAR(20)    NOT NULL,            -- CHEMLALI, CHETOUI, OUESLATI, ZALMATI, AUTRE
                            poids_kg        NUMERIC(10, 2) NOT NULL CHECK (poids_kg > 0),
                            statut          VARCHAR(20)    NOT NULL DEFAULT 'EN_ATTENTE',  -- EN_ATTENTE puis TRITUREE
                            observations    VARCHAR(255)
);
CREATE INDEX idx_livraisons_agriculteur ON livraisons (agriculteur_id);