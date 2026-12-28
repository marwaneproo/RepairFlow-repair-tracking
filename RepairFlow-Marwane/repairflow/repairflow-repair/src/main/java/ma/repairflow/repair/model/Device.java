package ma.repairflow.repair.model;

/** Le matériel déposé par le client. */
public class Device {

    private final String type;

    public Device(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
