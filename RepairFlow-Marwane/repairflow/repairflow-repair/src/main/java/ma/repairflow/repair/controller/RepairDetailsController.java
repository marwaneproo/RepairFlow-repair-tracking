package ma.repairflow.repair.controller;

import java.util.List;

import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;
import ma.repairflow.repair.model.RepairStatusHistory;
import ma.repairflow.repair.service.RepairService;
import ma.repairflow.repair.service.RepairStatusService;

/** Fiche d'un dossier, historique et changement d'état. */
public class RepairDetailsController {

    private final RepairService repairs;
    private final RepairStatusService statuses;
    private final String userName;

    public RepairDetailsController(RepairService repairs, RepairStatusService statuses, String userName) {
        this.repairs = repairs;
        this.statuses = statuses;
        this.userName = userName;
    }

    public RepairOrder order(long id) {
        return repairs.find(id);
    }

    /** Le dossier qui contient l'appareil. */
    public RepairOrder orderOfItem(long itemId) {
        return statuses.findOrderOf(itemId);
    }

    public List<RepairStatusHistory> history(long orderId) {
        return repairs.history(orderId);
    }

    public String trackingCode(long orderId) {
        return repairs.trackingCode(orderId);
    }

    public void changeStatus(long itemId, RepairStatus status) {
        statuses.change(itemId, status, userName);
    }
}
