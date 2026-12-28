package ma.repairflow.repair;

import javax.swing.JOptionPane;

import ma.repairflow.repair.controller.RepairController;
import ma.repairflow.repair.controller.RepairDetailsController;
import ma.repairflow.repair.controller.RepairListController;
import ma.repairflow.repair.controller.TrackingController;
import ma.repairflow.repair.dao.Database;
import ma.repairflow.repair.dao.RepairDAO;
import ma.repairflow.repair.dao.RepairItemDAO;
import ma.repairflow.repair.dao.TrackingDAO;
import ma.repairflow.repair.service.RepairService;
import ma.repairflow.repair.service.RepairStatusService;
import ma.repairflow.repair.service.TrackingService;

/** Assemble le module. C'est aussi le point d'accès pour l'application centrale. */
public record RepairModule(RepairController form, RepairListController list,
        RepairDetailsController details, TrackingController tracking,
        String userName, String workshopName, String workshopCity) {

    public static RepairModule create(Database database, String userName, String workshopName,
            String workshopCity, String trackingPrefix) {
        RepairItemDAO items = new RepairItemDAO();
        RepairDAO repairs = new RepairDAO(items);
        TrackingService tracking = new TrackingService(database, new TrackingDAO(), repairs, trackingPrefix);
        RepairService repairService = new RepairService(database, repairs, tracking);
        RepairStatusService statuses = new RepairStatusService(database, repairs, items);
        return new RepairModule(
                new RepairController(repairService, userName, workshopName),
                new RepairListController(repairService, userName),
                new RepairDetailsController(repairService, statuses, userName),
                new TrackingController(tracking),
                userName, workshopName, workshopCity);
    }

    /** Démarre avec la configuration ; affiche un message et retourne null en cas d'échec. */
    public static RepairModule start() {
        try {
            Database database = new Database(Config.databaseUrl(), Config.get("DB_USER"), Config.get("DB_PASSWORD"));
            return create(database, Config.get("APP_USER"), Config.get("WORKSHOP_NAME"),
                    Config.get("WORKSHOP_CITY"), Config.get("TRACKING_PREFIX"));
        } catch (RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Connexion à la base impossible.\nVérifiez que Docker est démarré (docker compose up -d db)\n"
                            + "et les valeurs du fichier .env.\n\nDétail : " + e.getMessage(),
                    "RepairFlow", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
