# Guide d'intégration pour Badr

- **Module** : `repairflow-repair` (`ma.repairflow:repairflow-repair`), packages `ma.repairflow.repair.*`.
- **Dépendances** : `mysql-connector-j` 9.1.0 ; JUnit 5.11.3 (tests). Police Inter incluse (licence dans `resources/fonts`).
- **Parent** : ajouter `<module>repairflow-repair</module>` au POM racine.
  Le `pom.xml` reçu déclare d'autres noms (`com.reparation`, `reparation-*`) : à harmoniser.
- **Persistance** : JDBC (et non Hibernate, prévu dans le POM reçu) ; à valider par l'équipe.
- **Base** : tables `repair_orders`, `repair_devices`, `repair_items`, `repair_tracking_codes`,
  `repair_status_history`. Le nom et le téléphone du client sont dans `repair_orders` : à relier
  à la table du module Clients quand elle sera connue.
- **Branchement** dans `repairflow-app` :

      Ui.install();
      RepairModule module = RepairModule.create(new Database(url, user, password),
              utilisateurConnecte, atelier, ville, "ATLAS");
      new MainFrame(module).setVisible(true);      // suivi public : new TrackingFrame(module)

  Le menu latéral est dans `view/MainFrame` : remplacer `otherModule(...)` par les écrans des autres modules.
- **À déplacer éventuellement dans `repairflow-common`** : `RepairStatus`, `Database`, `Ui`, `RoundButton`, `RoundField`, `Icons`.
- **Docker** : `docker-compose.yml` inchangé. `.env.example` : variables ajoutées à la fin.
