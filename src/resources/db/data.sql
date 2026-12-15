-- Données de démonstration, chargées uniquement si la base est vide
INSERT INTO utilisateur (nom, email, mot_de_passe_hache, role) VALUES
('Admin', 'admin@parkgreen.tn', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMINISTRATEUR'),
('Gestionnaire Démo', 'gestionnaire@parkgreen.tn', '2dace04e422ee55c3b62928a6f41ce67e8840665b11742c35266b7e5402d0000', 'GESTIONNAIRE'),
('Conducteur Démo', 'conducteur@parkgreen.tn', '1e1439312a7dd8ba8534c7161759bbecffd7057a8f4d7e2fb1cbe63838bb4732', 'CONDUCTEUR');

INSERT INTO parking (nom, type, adresse, ville, quartier, horaires, statut, gestionnaire_id) VALUES
('Parking Centre', 'PUBLIC', 'Avenue Habib Bourguiba', 'Tunis', 'Centre Ville', '24h/24', 'PUBLIE', 2),
('Parking Lac', 'PRIVE', 'Rue du Lac Léman', 'Tunis', 'Les Berges du Lac', '06:00-23:00', 'PUBLIE', 2),
('Parking Menzah', 'PRIVE', 'Avenue Principale', 'Tunis', 'El Menzah', '07:00-21:00', 'EN_ATTENTE_VALIDATION', 2);

INSERT INTO place (numero, statut_physique, est_reservable, parking_id) VALUES
(1, 'LIBRE', TRUE, 1), (2, 'LIBRE', TRUE, 1), (3, 'OCCUPEE', FALSE, 1),
(1, 'LIBRE', TRUE, 2), (2, 'INACCESSIBLE', FALSE, 2);

INSERT INTO tarif (type_tarif, montant, unite, parking_id) VALUES
('Standard', 1.50, 'heure', 1), ('Standard', 2.00, 'heure', 2);
