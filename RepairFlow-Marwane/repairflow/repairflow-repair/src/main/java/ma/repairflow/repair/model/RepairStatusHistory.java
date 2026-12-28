package ma.repairflow.repair.model;

import java.time.LocalDateTime;

/** Une ligne de la chronologie ; status est null pour les événements sans changement d'état. */
public record RepairStatusHistory(LocalDateTime time, String title, String detail, RepairStatus status) {
}
