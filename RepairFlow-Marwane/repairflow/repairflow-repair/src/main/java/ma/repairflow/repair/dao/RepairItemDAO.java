package ma.repairflow.repair.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ma.repairflow.repair.model.Device;
import ma.repairflow.repair.model.RepairItem;
import ma.repairflow.repair.model.RepairStatus;

public class RepairItemDAO {

    private final DeviceDAO devices = new DeviceDAO();

    public void save(Connection connection, long orderId, RepairItem item) throws SQLException {
        long deviceId = devices.save(connection, item.getDevice());
        item.setId(Database.insert(connection,
                "INSERT INTO repair_items (order_id, device_id, position, cause, cost, status) VALUES (?,?,?,?,?,?)",
                orderId, deviceId, item.getPosition(), item.getCause(), item.getCost(), item.getStatus().name()));
    }

    public List<RepairItem> findByOrder(Connection connection, long orderId) throws SQLException {
        String sql = "SELECT i.*, d.type FROM repair_items i JOIN repair_devices d ON d.id = i.device_id "
                + "WHERE i.order_id = ? ORDER BY i.position";
        try (PreparedStatement statement = Database.prepare(connection, sql, orderId);
                ResultSet row = statement.executeQuery()) {
            List<RepairItem> items = new ArrayList<>();
            while (row.next()) {
                RepairItem item = new RepairItem(new Device(row.getString("type")), row.getString("cause"),
                        row.getBigDecimal("cost"));
                item.setId(row.getLong("id"));
                item.setStatus(RepairStatus.valueOf(row.getString("status")));
                items.add(item);
            }
            return items;
        }
    }

    /** Retourne l'identifiant du dossier qui contient l'appareil. */
    public long findOrderId(Connection connection, long itemId) throws SQLException {
        try (PreparedStatement statement = Database.prepare(connection,
                "SELECT order_id FROM repair_items WHERE id = ?", itemId);
                ResultSet row = statement.executeQuery()) {
            if (!row.next()) {
                throw new SQLException("Appareil introuvable : " + itemId);
            }
            return row.getLong(1);
        }
    }

    public void updateStatus(Connection connection, long itemId, RepairStatus status) throws SQLException {
        try (PreparedStatement statement = Database.prepare(connection,
                "UPDATE repair_items SET status = ? WHERE id = ?", status.name(), itemId)) {
            statement.executeUpdate();
        }
    }
}
