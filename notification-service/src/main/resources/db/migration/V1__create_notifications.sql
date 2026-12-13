-- notification_db - V1 : historique des notifications envoyées
CREATE TABLE notifications (
    id                 BIGSERIAL PRIMARY KEY,
    type               VARCHAR(30)  NOT NULL,     -- LIVRAISON_ENREGISTREE, LOT_PRODUIT
    destinataire_email VARCHAR(120) NOT NULL,
    destinataire_nom   VARCHAR(120),
    sujet              VARCHAR(200) NOT NULL,
    contenu            TEXT         NOT NULL,
    reference_metier   VARCHAR(30),               -- référence de la livraison ou code du lot
    statut             VARCHAR(10)  NOT NULL,     -- ENVOYEE ou ECHEC
    message_erreur     VARCHAR(500),
    date_creation      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_notifications_destinataire ON notifications (destinataire_email);
