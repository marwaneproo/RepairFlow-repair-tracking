package ma.repairflow.repair.service;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

import ma.repairflow.repair.dao.Database;
import ma.repairflow.repair.dao.RepairDAO;
import ma.repairflow.repair.dao.TrackingDAO;
import ma.repairflow.repair.model.RepairStatus;
import ma.repairflow.repair.model.TrackingCode;

/** Codes de suivi : PREFIXE-1234. */
public class TrackingService {

    private final Database database;
    private final TrackingDAO codes;
    private final RepairDAO repairs;
    private final String prefix;
    private final SecureRandom random = new SecureRandom();

    public TrackingService(Database database, TrackingDAO codes, RepairDAO repairs, String prefix) {
        this.database = database;
        this.codes = codes;
        this.repairs = repairs;
        this.prefix = prefix.toUpperCase(Locale.ROOT);
    }

    /** Crée un code unique pour un nouveau dossier. */
    public TrackingCode generate(Connection connection, long orderId) throws SQLException {
        for (int attempt = 0; attempt < 100; attempt++) {
            String code = prefix + "-" + (1000 + random.nextInt(9000));
            if (codes.findOrderId(connection, code).isEmpty()) {
                codes.save(connection, code, orderId);
                return new TrackingCode(code, orderId);
            }
        }
        throw new SQLException("Impossible de générer un code de suivi libre.");
    }

    public String codeOf(long orderId) {
        return database.execute(connection -> codes.findCode(connection, orderId));
    }

    /** Tolère les minuscules, les espaces et le tiret long affiché sur les maquettes. */
    public String normalize(String input) {
        return input == null ? "" : input.replaceAll("\\s", "").replace('\u2013', '-').toUpperCase(Locale.ROOT);
    }

    public boolean isWellFormed(String code) {
        return code.matches(Pattern.quote(prefix) + "-\\d{4}");
    }

    /** État du dossier lié au code, sans aucune donnée personnelle. */
    public Optional<RepairStatus> statusOf(String code) {
        return database.execute(connection -> {
            Optional<Long> orderId = codes.findOrderId(connection, code);
            if (orderId.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(repairs.find(connection, orderId.get()).getStatus());
        });
    }
}
