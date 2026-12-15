

DROP DATABASE IF EXISTS parkgreen;
CREATE DATABASE parkgreen CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE parkgreen;

CREATE TABLE utilisateur (
                             id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
                             nom                 VARCHAR(100) NOT NULL,
                             email               VARCHAR(150) NOT NULL UNIQUE,
                             mot_de_passe_hache  VARCHAR(100) NOT NULL,
                             role                ENUM('CONDUCTEUR','GESTIONNAIRE','ADMINISTRATEUR') NOT NULL,
                             actif               BOOLEAN NOT NULL DEFAULT TRUE   -- compte suspendu par l'administrateur = FALSE
);

CREATE TABLE parking (
                         id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                         nom              VARCHAR(120) NOT NULL,
                         type             ENUM('PUBLIC','PRIVE') NOT NULL,
                         adresse          VARCHAR(200) NOT NULL,
                         ville            VARCHAR(80)  NOT NULL,
                         quartier         VARCHAR(80),
                         horaires         VARCHAR(100),
    -- RG02 : une nouvelle fiche doit etre validee par l'administrateur
                         statut           ENUM('EN_ATTENTE_VALIDATION','PUBLIE','REFUSE','FERME') NOT NULL DEFAULT 'EN_ATTENTE_VALIDATION',
                         latitude         DECIMAL(9,6) NULL,
                         longitude        DECIMAL(9,6) NULL,
                         gestionnaire_id  BIGINT NOT NULL,
                         FOREIGN KEY (gestionnaire_id) REFERENCES utilisateur(id),
                         INDEX idx_parking_ville_quartier (ville, quartier)
);

CREATE TABLE place (
                       id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                       numero           INT NOT NULL,
                       statut_physique  ENUM('LIBRE','OCCUPEE','INACCESSIBLE') NOT NULL DEFAULT 'LIBRE',
                       est_reservable   BOOLEAN NOT NULL DEFAULT FALSE,
                       parking_id       BIGINT NOT NULL,
                       FOREIGN KEY (parking_id) REFERENCES parking(id) ON DELETE CASCADE,
    -- RG03 : numero unique au sein de son parking
                       UNIQUE (parking_id, numero)
);

CREATE TABLE tarif (
                       id         BIGINT AUTO_INCREMENT PRIMARY KEY,
                       type_tarif VARCHAR(50) NOT NULL,
                       montant    DECIMAL(8,2) NOT NULL CHECK (montant >= 0),
                       unite      VARCHAR(20) NOT NULL,          -- ex: heure, jour
                       parking_id BIGINT NOT NULL,
                       FOREIGN KEY (parking_id) REFERENCES parking(id) ON DELETE CASCADE
);

CREATE TABLE reservation (
                             id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                             date_debut      DATETIME NOT NULL,
                             date_fin        DATETIME NOT NULL,
                             statut          ENUM('CONFIRMEE','ANNULEE') NOT NULL DEFAULT 'CONFIRMEE',
                             montant         DECIMAL(8,2),
                             conducteur_id   BIGINT NOT NULL,
                             place_id        BIGINT NOT NULL,
                             FOREIGN KEY (conducteur_id) REFERENCES utilisateur(id),
                             FOREIGN KEY (place_id)      REFERENCES place(id),
                             CHECK (date_fin > date_debut),
                             INDEX idx_resa_place_creneau (place_id, date_debut, date_fin)
);
-- RG06 : MySQL ne sait pas interdire le chevauchement avec une contrainte.
-- Il est verifie dans ReservationService, dans une transaction :
--   SELECT COUNT(*) FROM reservation
--   WHERE place_id = ? AND statut = 'CONFIRMEE'
--     AND date_debut < ?   -- nouvelle date_fin
--     AND date_fin   > ?   -- nouvelle date_debut
--   FOR UPDATE;
-- Si le resultat est 0, on INSERT ; sinon la place n'est pas reservable.

CREATE TABLE signalement (
                             id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
                             type                    ENUM('OCCUPEE','LIBEREE','INACCESSIBLE') NOT NULL,
                             description             VARCHAR(500),
                             date_creation           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- RG08 : d'abord en attente, jamais de modification directe de la place
                             statut_validation       ENUM('EN_ATTENTE','ACCEPTE','REJETE') NOT NULL DEFAULT 'EN_ATTENTE',
                             conducteur_id           BIGINT NOT NULL,
                             place_id                BIGINT NOT NULL,
                             gestionnaire_id         BIGINT NULL,
                             date_validation         DATETIME NULL,
                             commentaire_gestionnaire VARCHAR(500),
                             FOREIGN KEY (conducteur_id)   REFERENCES utilisateur(id),
                             FOREIGN KEY (place_id)        REFERENCES place(id),
                             FOREIGN KEY (gestionnaire_id) REFERENCES utilisateur(id)
);

CREATE TABLE notification (
                              id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                              message        VARCHAR(300) NOT NULL,
                              date_creation  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              statut         ENUM('NON_LUE','LUE') NOT NULL DEFAULT 'NON_LUE',
                              utilisateur_id BIGINT NOT NULL,
                              FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id) ON DELETE CASCADE
);

CREATE TABLE ecoscore (
                          id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                          temps_economise  DOUBLE NOT NULL DEFAULT 0,   -- estimation (RG10)
                          distance_evitee  DOUBLE NOT NULL DEFAULT 0,   -- estimation
                          co2_estime       DOUBLE NOT NULL DEFAULT 0,   -- estimation
                          conducteur_id    BIGINT NOT NULL,
                          FOREIGN KEY (conducteur_id) REFERENCES utilisateur(id) ON DELETE CASCADE
);

CREATE TABLE historique_statut (
                                   id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   ancien_statut    VARCHAR(30) NOT NULL,
                                   nouveau_statut   VARCHAR(30) NOT NULL,
                                   date_changement  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   source           VARCHAR(50) NOT NULL,        -- ex: GESTIONNAIRE, SIGNALEMENT_ACCEPTE
                                   place_id         BIGINT NOT NULL,
                                   utilisateur_id   BIGINT NOT NULL,
                                   FOREIGN KEY (place_id)       REFERENCES place(id) ON DELETE CASCADE,
                                   FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
);