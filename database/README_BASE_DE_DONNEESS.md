# PARKGREEN : utiliser la base de données

L'application Java est le *bureau*, MySQL est le *classeur* où tout est rangé.

## 1. Avant de commencer

Installer **XAMPP** (MySQL), **Java 17** et **IntelliJ**.

## 2. Démarrer MySQL

Ouvrir **XAMPP** et cliquer sur **Start** à côté de **MySQL** (la ligne devient verte). À faire à chaque fois, avant de lancer l'application.

## 3. Créer la base (une seule fois)

Dans le dossier `database/`, il y a deux fichiers. Les importer **dans cet ordre** :

1. Ouvrir `http://localhost/phpmyadmin` (Apache doit être démarré dans XAMPP).
2. Cliquer sur **Importer**, choisir **`schema.sql`**, puis **Importer**.
3. Refaire la même chose avec **`data.sql`**.

> `schema.sql` efface la base et crée les tables vides. `data.sql` ajoute des données de test.

## 4. Relier l'application

1. Dans `config/`, copier `db.properties.example` et renommer la copie **`db.properties`**.
2. Avec XAMPP, laisser `db.user=root` et `db.password=` (vide).
3. Ne **jamais** envoyer `db.properties` sur GitHub : il reste sur ton ordinateur.

## 5. Lancer l'application

Dans IntelliJ, lancer **`Launcher.java`** (dossier `src/java/view/`).

Comptes de test (mot de passe **`1234`**) :

| Rôle | E-mail |
|---|---|
| Administrateur | `admin@parkgreen.tn` |
| Gestionnaire | `gest@parkgreen.tn` |
| Conducteur | `conducteur@parkgreen.tn` |

## 6. Problèmes fréquents

| Message | Solution |
|---|---|
| *Erreur base de données* | Démarrer MySQL dans XAMPP, vérifier `db.properties` |
| *Aucun compte trouvé* | Importer de nouveau `schema.sql` puis `data.sql` |
| *Unknown column 'actif'* | Importer de nouveau `schema.sql` puis `data.sql` |
| *Composants JavaFX manquants* | Lancer `Launcher.java`, pas `MainApp.java` |

## 7. Tout remettre à zéro

Importer de nouveau `schema.sql`, puis `data.sql`.
