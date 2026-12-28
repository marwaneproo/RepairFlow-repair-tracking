package ma.repairflow.repair.exception;

/** Erreur d'accès à MySQL. */
public class DatabaseException extends RuntimeException {
    public DatabaseException(Throwable cause) {
        super("La base de données est inaccessible ou a refusé l'opération.", cause);
    }
}
