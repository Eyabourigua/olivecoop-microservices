-- =========================================================
--  auth_db - V1 : tables des utilisateurs et des rôles
--  Ce script est exécuté automatiquement par Flyway au premier démarrage.
-- =========================================================
CREATE TABLE roles (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE utilisateurs (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(120) NOT NULL UNIQUE,
    password      VARCHAR(100) NOT NULL,          -- empreinte BCrypt, jamais le mot de passe en clair
    nom_complet   VARCHAR(100) NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Association ManyToMany Utilisateur <-> Role
CREATE TABLE utilisateur_roles (
    utilisateur_id BIGINT NOT NULL REFERENCES utilisateurs (id) ON DELETE CASCADE,
    role_id        BIGINT NOT NULL REFERENCES roles (id),
    PRIMARY KEY (utilisateur_id, role_id)
);

-- Rôles de l'application :
--  ROLE_ADMIN : gérant de la coopérative (toutes les opérations, y compris suppressions)
--  ROLE_AGENT : agent du moulin (enregistre agriculteurs, livraisons et lots d'huile)
INSERT INTO roles (name) VALUES ('ROLE_ADMIN'), ('ROLE_AGENT');
