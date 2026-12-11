-- agriculteur_db - V1 : table des agriculteurs adhérents
CREATE TABLE agriculteurs (
                              id              BIGSERIAL PRIMARY KEY,
                              cin             VARCHAR(8)    NOT NULL UNIQUE,
                              nom             VARCHAR(60)   NOT NULL,
                              prenom          VARCHAR(60)   NOT NULL,
                              telephone       VARCHAR(20)   NOT NULL,
                              email           VARCHAR(120)  NOT NULL,
                              region          VARCHAR(60)   NOT NULL,
                              superficie_ha   NUMERIC(8, 2) NOT NULL CHECK (superficie_ha > 0),
                              nombre_oliviers INTEGER       NOT NULL CHECK (nombre_oliviers >= 0),
                              date_adhesion   DATE          NOT NULL DEFAULT CURRENT_DATE,
                              actif           BOOLEAN       NOT NULL DEFAULT TRUE
);