-- Schéma PARKGREEN (annexe D du cahier de conception), compatible H2
CREATE TABLE IF NOT EXISTS utilisateur (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mot_de_passe_hache VARCHAR(64) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('CONDUCTEUR','GESTIONNAIRE','ADMINISTRATEUR')),
    actif BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE IF NOT EXISTS parking (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    type VARCHAR(10) NOT NULL CHECK (type IN ('PUBLIC','PRIVE')),
    adresse VARCHAR(200) NOT NULL,
    ville VARCHAR(80) NOT NULL,
    quartier VARCHAR(80),
    horaires VARCHAR(20) NOT NULL,
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE_VALIDATION',
    latitude DOUBLE,
    longitude DOUBLE,
    gestionnaire_id BIGINT NOT NULL REFERENCES utilisateur(id)
);
CREATE TABLE IF NOT EXISTS place (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero INT NOT NULL,
    statut_physique VARCHAR(20) NOT NULL DEFAULT 'LIBRE',
    est_reservable BOOLEAN NOT NULL DEFAULT FALSE,
    parking_id BIGINT NOT NULL REFERENCES parking(id),
    UNIQUE (parking_id, numero)
);
CREATE TABLE IF NOT EXISTS tarif (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type_tarif VARCHAR(50) NOT NULL,
    montant DECIMAL(8,2) NOT NULL CHECK (montant >= 0),
    unite VARCHAR(10) NOT NULL,
    parking_id BIGINT NOT NULL REFERENCES parking(id)
);
CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    date_debut TIMESTAMP NOT NULL,
    date_fin TIMESTAMP NOT NULL,
    statut VARCHAR(20) NOT NULL,
    montant DECIMAL(8,2) NOT NULL,
    conducteur_id BIGINT NOT NULL REFERENCES utilisateur(id),
    place_id BIGINT NOT NULL REFERENCES place(id),
    CHECK (date_fin > date_debut)
);
CREATE TABLE IF NOT EXISTS signalement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(30) NOT NULL,
    description VARCHAR(500) NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    statut_validation VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    conducteur_id BIGINT NOT NULL REFERENCES utilisateur(id),
    place_id BIGINT NOT NULL REFERENCES place(id),
    gestionnaire_id BIGINT REFERENCES utilisateur(id),
    date_validation TIMESTAMP,
    commentaire_gestionnaire VARCHAR(500)
);
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    message VARCHAR(500) NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    statut VARCHAR(10) NOT NULL DEFAULT 'NON_LUE',
    utilisateur_id BIGINT NOT NULL REFERENCES utilisateur(id)
);
CREATE TABLE IF NOT EXISTS ecoscore (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    temps_economise DOUBLE NOT NULL DEFAULT 0,
    distance_evitee DOUBLE NOT NULL DEFAULT 0,
    co2_estime DOUBLE NOT NULL DEFAULT 0,
    conducteur_id BIGINT NOT NULL REFERENCES utilisateur(id)
);
CREATE TABLE IF NOT EXISTS historique_statut (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ancien_statut VARCHAR(20) NOT NULL,
    nouveau_statut VARCHAR(20) NOT NULL,
    date_changement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    source VARCHAR(30) NOT NULL,
    place_id BIGINT NOT NULL REFERENCES place(id),
    utilisateur_id BIGINT NOT NULL REFERENCES utilisateur(id)
);
