package ma.repairflow.repair.controller;

import java.time.LocalDate;
import java.util.List;

import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;
import ma.repairflow.repair.service.RepairService;

/** Tableau de bord et liste des dossiers du réparateur connecté. */
public class RepairListController {

    private final RepairService repairs;
    private final String userName;

    public RepairListController(RepairService repairs, String userName) {
        this.repairs = repairs;
        this.userName = userName;
    }

    public List<RepairOrder> all() {
        return repairs.findByOwner(userName);
    }

    public List<RepairOrder> search(String text, RepairStatus status, LocalDate since) {
        return RepairService.filter(all(), text, status, since);
    }
}
