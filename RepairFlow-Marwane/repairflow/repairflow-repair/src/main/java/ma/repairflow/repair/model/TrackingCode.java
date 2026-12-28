package ma.repairflow.repair.model;

/** Code communiqué au client, lié à un dossier. */
public record TrackingCode(String code, long orderId) {
}
