package ma.repairflow.repair.dao;

import java.sql.Connection;
import java.sql.SQLException;

import ma.repairflow.repair.model.Device;

public class DeviceDAO {

    public long save(Connection connection, Device device) throws SQLException {
        return Database.insert(connection, "INSERT INTO repair_devices (type) VALUES (?)", device.getType());
    }
}
