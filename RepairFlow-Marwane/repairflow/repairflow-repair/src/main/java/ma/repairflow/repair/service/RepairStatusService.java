package ma.repairflow.repair.service;

import ma.repairflow.repair.dao.Database;
import ma.repairflow.repair.dao.RepairDAO;
import ma.repairflow.repair.dao.RepairItemDAO;
import ma.repairflow.repair.exception.ValidationException;
import ma.repairflow.repair.model.RepairItem;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;
import ma.repairflow.repair.model.RepairStatusHistory;

public class RepairStatusService {

    private final Database database;
    private final RepairDAO repairs;
    private final RepairItemDAO items;

    public RepairStatusService(Database database, RepairDAO repairs, RepairItemDAO items) {
        this.database = database;
        this.repairs = repairs;
        this.items = items;
    }

    public RepairOrder findOrderOf(long itemId) {
        return database.execute(connection -> repairs.find(connection, items.findOrderId(connection, itemId)));
    }

    /** Change l'état d'un appareil et l'ajoute à l'historique. */
    public void change(long itemId, RepairStatus status, String userName) {
        if (status == null) {
            throw new ValidationException("Sélectionnez un état.");
        }
        database.execute(connection -> {
            RepairOrder order = repairs.find(connection, items.findOrderId(connection, itemId));
            if (!order.getOwnerName().equals(userName)) {
                throw new ValidationException("Seul le réparateur qui a enregistré le dossier peut modifier les états.");
            }
            RepairItem item = order.getItems().stream().filter(i -> i.getId() == itemId).findFirst().orElseThrow();
            if (item.getStatus() == status) {
                throw new ValidationException("L'appareil est déjà dans cet état.");
            }
            items.updateStatus(connection, itemId, status);
            repairs.addHistory(connection, order.getId(), new RepairStatusHistory(RepairService.now(),
                    "Appareil " + item.getNumber() + " : état mis à jour",
                    item.getDevice().getType() + " · " + userName, status));
            return null;
        });
    }
}
