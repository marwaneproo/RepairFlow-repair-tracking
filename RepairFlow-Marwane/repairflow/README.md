# RepairFlow – Module « Réparation et Suivi » (Marwane)

Application Java 17 / Swing, base MySQL partagée (Docker), accès JDBC avec requêtes préparées.

## Fonctionnalités
| Maquette | Écran |
|---|---|
| 1 | Tableau des réparations (compteurs, dossiers récents) |
| 2, 12 | Liste, recherche (référence, nom, téléphone), filtres état/période, pagination, aucun résultat |
| 3 | Nouvelle réparation (plusieurs appareils, avance, résumé financier en direct) |
| 4 | Fiche dossier |
| 5 | Changement d'état d'un appareil (réservé au réparateur du dossier) |
| 6 | Historique |
| 7 | Dossier enregistré et code de suivi |
| 8 à 11 | Suivi public : saisie, résultat, code non reconnu, aucune réparation |

Règles : appareil créé « En cours » ; tout changement d'état est permis ; état du dossier par priorité
Bloqué > En cours > Terminé > Livré (Annulé si tous annulés) ; code `ATLAS-1234` ; référence `RF-1001`, `RF-1002`...

## Démarrage
Prérequis : Docker Desktop, JDK 17 ou plus, Eclipse IDE for Java Developers (Maven inclus), Internet au premier import.


1. Extraire le ZIP.
2. Dans le dossier `repairflow` : `docker compose up -d db adminer`
   (ne pas lancer le service `dev` : son dossier `docker/dev` appartient au projet d'équipe et n'est pas dans ce ZIP).
3. Attendre que `docker compose ps` indique `db` comme *healthy*.
4. Eclipse : *File > Import > Maven > Existing Maven Projects* > choisir `repairflow/repairflow-repair` > *Finish*.
5. Clic droit sur `RepairApp.java` > *Run As > Java Application* (espace réparateur).
6. Clic droit sur `TrackingApp.java` > *Run As > Java Application* (suivi public client).

En ligne de commande, depuis `repairflow-repair` (Maven installé) :

    mvn compile exec:java
    mvn compile exec:java -Dexec.mainClass=ma.repairflow.repair.TrackingApp

## Configuration
Sans fichier `.env`, les valeurs de `.env.example` sont utilisées. Pour les changer : copier `.env.example`
en `.env` à côté de `docker-compose.yml`. Les variables d'environnement restent prioritaires.
`APP_USER`, `WORKSHOP_NAME`, `WORKSHOP_CITY`, `TRACKING_PREFIX`, `DB_HOST` sont propres à ce module.

## Accès
- Application : fenêtres Swing (il n'y a ni page web ni API).
- MySQL : `localhost:3307`, base `gestion_reparations`.
- Adminer : http://localhost:8081 (serveur `db`, utilisateur et mot de passe du fichier `.env`).

## Architecture (`ma.repairflow.repair`)
`view` (Swing) → `controller` → `service` → `dao` (JDBC) → MySQL ; `model`, `validation`, `exception`.
Les tables `repair_*` sont créées au premier lancement (`src/main/resources/schema.sql`).

## Tests
`mvn test` : règles métier. `mvn test -Ddb.test=true` : parcours complet sur la base
(ajoute un dossier de test ; base démarrée obligatoire).

## Ce qui a été vérifié
- Compilation Java 17, 3 tests réussis et captures de tous les écrans sous Linux.
- Base de test : MySQL 8.0 local avec le pilote JDBC MariaDB.
- **Non testé** : Docker (`mysql:8.4`), le pilote `mysql-connector-j` 9.1.0, le build Maven, l'import Eclipse, Windows.

## Limites connues
- Pas d'écran de connexion : le réparateur vient de `APP_USER`.
- Clients, Caisse, Prêts, Profil affichent « module d'un autre membre ».
- Pas de modification des données d'un dossier (hors états), ni filtre technicien, commentaire, impression,
  export, QR ou bouton de copie : absents des maquettes (certains sont cités dans le document Word).
- Notes de conception des maquettes non reproduites (« À confirmer », « Communication au client »).
- Les accès à la base se font dans le fil graphique ; la liste est filtrée en mémoire.
