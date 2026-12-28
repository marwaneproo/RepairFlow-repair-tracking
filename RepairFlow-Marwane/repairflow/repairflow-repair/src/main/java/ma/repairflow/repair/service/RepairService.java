package ma.repairflow.repair.service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import ma.repairflow.repair.dao.Database;
import ma.repairflow.repair.dao.RepairDAO;
import ma.repairflow.repair.exception.ValidationException;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;
import ma.repairflow.repair.model.RepairStatusHistory;

public class RepairService {

    private final Database database;
    private final RepairDAO repairs;
    private final TrackingService tracking;

    public RepairService(Database database, RepairDAO repairs, TrackingService tracking) {
        this.database = database;
        this.repairs = repairs;
        this.tracking = tracking;
    }

    /** Enregistre le dossier, son code de suivi et les deux premiers événements. */
    public long create(RepairOrder order, String workshop) {
        if (order.getItems().isEmpty()) {
            throw new ValidationException("Ajoutez au moins un appareil.");
        }
        if (order.getRemaining().signum() < 0) {
            throw new ValidationException("L'avance ne peut pas dépasser le total des appareils.");
        }
        return database.execute(connection -> {
            repairs.save(connection, order);
            tracking.generate(connection, order.getId());
            int count = order.getItems().size();
            repairs.addHistory(connection, order.getId(), new RepairStatusHistory(order.getCreatedAt(),
                    "Dossier créé", order.getOwnerName() + " · " + workshop, null));
            repairs.addHistory(connection, order.getId(), new RepairStatusHistory(order.getCreatedAt(),
                    "Code de suivi généré",
                    "Dossier " + order.getReference() + " · " + count + (count > 1 ? " appareils" : " appareil"),
                    null));
            return order.getId();
        });
    }

    public RepairOrder find(long id) {
        return database.execute(connection -> repairs.find(connection, id));
    }

    public List<RepairOrder> findByOwner(String owner) {
        return database.execute(connection -> repairs.findByOwner(connection, owner));
    }

    public List<RepairStatusHistory> history(long orderId) {
        return database.execute(connection -> repairs.findHistory(connection, orderId));
    }

    public String trackingCode(long orderId) {
        return tracking.codeOf(orderId);
    }

    /** Filtre par référence, nom ou téléphone, puis par état et date minimale (null = pas de filtre). */
    public static List<RepairOrder> filter(List<RepairOrder> orders, String search, RepairStatus status,
            LocalDate since) {
        String text = simplify(search);
        String digits = text.replaceAll("[ .-]", "");
        return orders.stream()
                .filter(o -> text.isEmpty()
                        || simplify(o.getReference()).contains(text)
                        || simplify(o.getClientName()).contains(text)
                        || digits.matches("\\d+") && o.getPhone().replace(" ", "").contains(digits))
                .filter(o -> status == null || o.getStatus() == status)
                .filter(o -> since == null || !o.getCreatedAt().isBefore(since.atStartOfDay()))
                .toList();
    }

    /** Minuscules sans accents. */
    private static String simplify(String value) {
        return Normalizer.normalize(value == null ? "" : value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    public static LocalDateTime now() {
        return LocalDateTime.now().withNano(0);
    }
}
