package ma.repairflow.repair.exception;

/** Saisie ou action refusée ; le message est affiché à l'utilisateur. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
