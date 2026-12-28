package ma.repairflow.repair.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Un dossier de réparation. */
public class RepairOrder {

    private Long id;

    private String clientName;

    private String phone;

    private BigDecimal advance;

    private String ownerName;

    private LocalDateTime createdAt;

    private final List<RepairItem> items = new ArrayList<>();

    public RepairOrder(String clientName, String phone, BigDecimal advance, String ownerName,
            LocalDateTime createdAt) {
        this.clientName = clientName;
        this.phone = phone;
        this.advance = advance;
        this.ownerName = ownerName;
        this.createdAt = createdAt;
    }

    public void addItem(RepairItem item) {
        item.setPosition(items.size() + 1);
        items.add(item);
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getReference() {
        return "RF-" + (1000 + id);
    }

    public String getClientName() {
        return clientName;
    }

    public String getPhone() {
        return phone;
    }

    public BigDecimal getAdvance() {
        return advance;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<RepairItem> getItems() {
        return items;
    }

    public BigDecimal getTotal() {
        return items.stream().map(RepairItem::getCost).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getRemaining() {
        return getTotal().subtract(advance);
    }

    public RepairStatus getStatus() {
        return RepairStatus.overall(items.stream().map(RepairItem::getStatus).toList());
    }
}
