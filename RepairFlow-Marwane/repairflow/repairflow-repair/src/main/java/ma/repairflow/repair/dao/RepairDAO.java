package ma.repairflow.repair.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ma.repairflow.repair.model.RepairItem;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;
import ma.repairflow.repair.model.RepairStatusHistory;

public class RepairDAO {

    private final RepairItemDAO items;

    public RepairDAO(RepairItemDAO items) {
        this.items = items;
    }

    public void save(Connection connection, RepairOrder order) throws SQLException {
        order.setId(Database.insert(connection,
                "INSERT INTO repair_orders (client_name, phone, advance, owner_name, created_at) VALUES (?,?,?,?,?)",
                order.getClientName(), order.getPhone(), order.getAdvance(), order.getOwnerName(),
                order.getCreatedAt()));
        for (RepairItem item : order.getItems()) {
            items.save(connection, order.getId(), item);
        }
    }

    public RepairOrder find(Connection connection, long id) throws SQLException {
        List<RepairOrder> found = query(connection, "SELECT * FROM repair_orders WHERE id = ?", id);
        if (found.isEmpty()) {
            throw new SQLException("Dossier introuvable : " + id);
        }
        return found.get(0);
    }

    /** Les dossiers d'un réparateur, du plus récent au plus ancien. */
    public List<RepairOrder> findByOwner(Connection connection, String owner) throws SQLException {
        return query(connection,
                "SELECT * FROM repair_orders WHERE owner_name = ? ORDER BY created_at DESC, id DESC", owner);
    }

    private List<RepairOrder> query(Connection connection, String sql, Object value) throws SQLException {
        List<RepairOrder> orders = new ArrayList<>();
        try (PreparedStatement statement = Database.prepare(connection, sql, value);
                ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                RepairOrder order = new RepairOrder(row.getString("client_name"), row.getString("phone"),
                        row.getBigDecimal("advance"), row.getString("owner_name"),
                        row.getObject("created_at", LocalDateTime.class));
                order.setId(row.getLong("id"));
                orders.add(order);
            }
        }
        for (RepairOrder order : orders) {
            items.findByOrder(connection, order.getId()).forEach(order::addItem);
        }
        return orders;
    }

    public void addHistory(Connection connection, long orderId, RepairStatusHistory event) throws SQLException {
        Database.insert(connection,
                "INSERT INTO repair_status_history (order_id, event_time, title, detail, status) VALUES (?,?,?,?,?)",
                orderId, event.time(), event.title(), event.detail(),
                event.status() == null ? null : event.status().name());
    }

    public List<RepairStatusHistory> findHistory(Connection connection, long orderId) throws SQLException {
        String sql = "SELECT * FROM repair_status_history WHERE order_id = ? ORDER BY event_time DESC, id DESC";
        try (PreparedStatement statement = Database.prepare(connection, sql, orderId);
                ResultSet row = statement.executeQuery()) {
            List<RepairStatusHistory> events = new ArrayList<>();
            while (row.next()) {
                String status = row.getString("status");
                events.add(new RepairStatusHistory(row.getObject("event_time", LocalDateTime.class),
                        row.getString("title"), row.getString("detail"),
                        status == null ? null : RepairStatus.valueOf(status)));
            }
            return events;
        }
    }
}
