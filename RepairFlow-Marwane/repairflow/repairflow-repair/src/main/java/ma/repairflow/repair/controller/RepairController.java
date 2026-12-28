package ma.repairflow.repair.controller;

import java.math.BigDecimal;
import java.util.List;

import ma.repairflow.repair.model.Device;
import ma.repairflow.repair.model.RepairItem;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.service.RepairService;
import ma.repairflow.repair.validation.RepairValidator;

/** Création d'un dossier. */
public class RepairController {

    /** Texte saisi pour un appareil. */
    public record ItemInput(String type, String cause, String cost) {
    }

    private final RepairService repairs;
    private final String userName;
    private final String workshop;

    public RepairController(RepairService repairs, String userName, String workshop) {
        this.repairs = repairs;
        this.userName = userName;
        this.workshop = workshop;
    }

    public long save(String name, String phone, List<ItemInput> inputs, String advance) {
        String clientName = RepairValidator.name(name);
        String clientPhone = RepairValidator.phone(phone);
        BigDecimal received = advance.isBlank() ? BigDecimal.ZERO
                : RepairValidator.amount(advance, "L'avance reçue");
        RepairOrder order = new RepairOrder(clientName, clientPhone, received, userName, RepairService.now());
        for (int i = 0; i < inputs.size(); i++) {
            ItemInput input = inputs.get(i);
            String suffix = " de l'appareil " + (i + 1);
            order.addItem(new RepairItem(
                    new Device(RepairValidator.text(input.type(), "Le type" + suffix)),
                    RepairValidator.text(input.cause(), "La cause" + suffix),
                    RepairValidator.amount(input.cost(), "Le coût" + suffix)));
        }
        return repairs.create(order, workshop);
    }
}
