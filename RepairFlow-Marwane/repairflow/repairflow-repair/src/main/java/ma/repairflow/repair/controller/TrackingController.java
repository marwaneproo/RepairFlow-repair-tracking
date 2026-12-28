package ma.repairflow.repair.controller;

import ma.repairflow.repair.model.RepairStatus;
import ma.repairflow.repair.service.TrackingService;

/** Suivi public : ne renvoie que le code et l'état, aucune donnée personnelle. */
public class TrackingController {

    public enum Outcome {
        FOUND, INVALID_CODE, NOT_FOUND
    }

    public record Result(Outcome outcome, String code, RepairStatus status) {
    }

    private final TrackingService tracking;

    public TrackingController(TrackingService tracking) {
        this.tracking = tracking;
    }

    public Result search(String input) {
        String code = tracking.normalize(input);
        if (!tracking.isWellFormed(code)) {
            return new Result(Outcome.INVALID_CODE, code, null);
        }
        return tracking.statusOf(code)
                .map(status -> new Result(Outcome.FOUND, code, status))
                .orElse(new Result(Outcome.NOT_FOUND, code, null));
    }
}
