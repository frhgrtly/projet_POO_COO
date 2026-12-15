-- PARKGREEN - data.sql : donnees de demonstration
-- Les 3 premiers comptes ont les memes id/emails que ceux crees par AuthService (src/java/service/AuthService.java).
-- Mot de passe de TOUS les comptes : 1234  (SHA-256, comme AuthService.hacherMotDePasse)
USE parkgreen;

INSERT INTO utilisateur (id, nom, email, mot_de_passe_hache, role) VALUES
                                                                       (1, 'Farah Admin',        'admin@parkgreen.tn',      '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'ADMINISTRATEUR'),
                                                                       (2, 'Karim Gestionnaire', 'gest@parkgreen.tn',       '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'GESTIONNAIRE'),
                                                                       (3, 'Sami Conducteur',    'conducteur@parkgreen.tn', '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'CONDUCTEUR'),
                                                                       (4, 'Leila Gestionnaire', 'leila@parkgreen.tn',      '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'GESTIONNAIRE'),
                                                                       (5, 'Nour Conductrice',   'nour@parkgreen.tn',       '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4', 'CONDUCTEUR');

-- Karim (id 2) gere les parkings 1 et 2 ; Leila (id 4) gere les parkings 3 et 4
INSERT INTO parking (id, nom, type, adresse, ville, quartier, horaires, statut, latitude, longitude, gestionnaire_id) VALUES
                                                                                                                          (1, 'Parking Centre Ville',   'PUBLIC', 'Avenue Habib Bourguiba',  'Tunis',    'Centre Ville',       '06:00-23:00', 'PUBLIE', 36.800000, 10.180000, 2),
                                                                                                                          (2, 'Parking Lac 1',          'PRIVE',  'Rue du Lac Biwa',         'Tunis',    'Les Berges du Lac',  '24h/24',      'PUBLIE', 36.832000, 10.234000, 2),
                                                                                                                          (3, 'Parking Carthage',       'PUBLIC', 'Avenue de la Republique', 'Carthage', 'Carthage Byrsa',     '07:00-21:00', 'PUBLIE', 36.853000, 10.323000, 4),
                                                                                                                          (4, 'Parking Nouveau (test)', 'PRIVE',  'Rue de Marseille',        'Tunis',    'Lafayette',          '08:00-20:00', 'EN_ATTENTE_VALIDATION', NULL, NULL, 4);

INSERT INTO tarif (type_tarif, montant, unite, parking_id) VALUES
                                                               ('Standard', 1.50, 'heure', 1), ('Journee', 12.00, 'jour', 1),
                                                               ('Standard', 3.00, 'heure', 2), ('Journee', 20.00, 'jour', 2),
                                                               ('Standard', 1.00, 'heure', 3),
                                                               ('Standard', 2.00, 'heure', 4);

-- Places (ids : parking 1 = 1..5, parking 2 = 6..10, parking 3 = 11..15, parking 4 = 16)
INSERT INTO place (numero, statut_physique, est_reservable, parking_id) VALUES
                                                                            (1,'LIBRE',TRUE,1),(2,'LIBRE',TRUE,1),(3,'OCCUPEE',FALSE,1),(4,'LIBRE',FALSE,1),(5,'INACCESSIBLE',FALSE,1),
                                                                            (1,'LIBRE',TRUE,2),(2,'LIBRE',TRUE,2),(3,'LIBRE',TRUE,2),(4,'OCCUPEE',TRUE,2),(5,'LIBRE',FALSE,2),
                                                                            (1,'LIBRE',FALSE,3),(2,'LIBRE',FALSE,3),(3,'OCCUPEE',FALSE,3),(4,'LIBRE',TRUE,3),(5,'LIBRE',TRUE,3),
                                                                            (1,'LIBRE',TRUE,4);

INSERT INTO reservation (date_debut, date_fin, statut, montant, conducteur_id, place_id) VALUES
                                                                                             ('2026-12-20 09:00:00','2026-12-20 11:00:00','CONFIRMEE',  3.00, 3, 1),
                                                                                             ('2026-12-20 11:00:00','2026-12-20 12:00:00','CONFIRMEE',  1.50, 5, 1),   -- colle a la precedente, sans chevauchement
                                                                                             ('2026-12-21 14:00:00','2026-12-21 18:00:00','ANNULEE',   12.00, 3, 6),
                                                                                             ('2026-12-22 08:00:00','2026-12-22 10:00:00','CONFIRMEE',  6.00, 5, 7);

INSERT INTO signalement (type, description, statut_validation, conducteur_id, place_id, gestionnaire_id, date_validation, commentaire_gestionnaire) VALUES
                                                                                                                                                        ('OCCUPEE',      'Vehicule gare sur la place 3',      'EN_ATTENTE', 3, 3, NULL, NULL, NULL),
                                                                                                                                                        ('INACCESSIBLE', 'Barriere cassee devant la place 5', 'ACCEPTE',    5, 5, 2, NOW(), 'Confirme sur place'),
                                                                                                                                                        ('LIBEREE',      'La place 4 du Lac est libre',       'REJETE',     3, 9, 2, NOW(), 'Toujours occupee');

INSERT INTO historique_statut (ancien_statut, nouveau_statut, source, place_id, utilisateur_id) VALUES
    ('LIBRE','INACCESSIBLE','SIGNALEMENT_ACCEPTE', 5, 2);

INSERT INTO notification (message, statut, utilisateur_id) VALUES
                                                               ('Votre reservation du 20/12 a 09:00 est confirmee.', 'NON_LUE', 3),
                                                               ('Votre signalement sur la place 5 a ete accepte.',  'NON_LUE', 5),
                                                               ('Nouveau signalement sur la place 3 de Parking Centre Ville.', 'NON_LUE', 2),
                                                               ('Nouvelle fiche de parking en attente de validation.', 'NON_LUE', 1);

INSERT INTO ecoscore (temps_economise, distance_evitee, co2_estime, conducteur_id) VALUES
                                                                                       (12.0, 1.8, 0.40, 3), (8.0, 1.2, 0.28, 5);