package ma.repairflow.repair.model;

import java.math.BigDecimal;

/** Un appareil à réparer dans un dossier. */
public class RepairItem {

    private Long id;

    private final Device device;

    private int position;

    private final String cause;

    private final BigDecimal cost;

    private RepairStatus status = RepairStatus.EN_COURS;

    public RepairItem(Device device, String cause, BigDecimal cost) {
        this.device = device;
        this.cause = cause;
        this.cost = cost;
    }

    void setPosition(int position) {
        this.position = position;
    }

    public int getPosition() {
        return position;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public Device getDevice() {
        return device;
    }

    /** Numéro affiché : "01", "02"... */
    public String getNumber() {
        return String.format("%02d", position);
    }

    public String getCause() {
        return cause;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public RepairStatus getStatus() {
        return status;
    }

    public void setStatus(RepairStatus status) {
        this.status = status;
    }
}
