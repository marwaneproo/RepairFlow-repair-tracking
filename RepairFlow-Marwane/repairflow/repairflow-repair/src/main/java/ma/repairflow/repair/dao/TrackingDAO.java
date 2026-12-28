package ma.repairflow.repair.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class TrackingDAO {

    public void save(Connection connection, String code, long orderId) throws SQLException {
        Database.insert(connection, "INSERT INTO repair_tracking_codes (code, order_id) VALUES (?, ?)",
                code, orderId);
    }

    public Optional<Long> findOrderId(Connection connection, String code) throws SQLException {
        try (PreparedStatement statement = Database.prepare(connection,
                "SELECT order_id FROM repair_tracking_codes WHERE code = ?", code);
                ResultSet row = statement.executeQuery()) {
            return row.next() ? Optional.of(row.getLong(1)) : Optional.empty();
        }
    }

    public String findCode(Connection connection, long orderId) throws SQLException {
        try (PreparedStatement statement = Database.prepare(connection,
                "SELECT code FROM repair_tracking_codes WHERE order_id = ?", orderId);
                ResultSet row = statement.executeQuery()) {
            if (!row.next()) {
                throw new SQLException("Aucun code pour le dossier " + orderId);
            }
            return row.getString(1);
        }
    }
}
