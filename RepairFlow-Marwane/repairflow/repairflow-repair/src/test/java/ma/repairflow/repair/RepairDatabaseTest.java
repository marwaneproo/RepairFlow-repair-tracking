package ma.repairflow.repair;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import ma.repairflow.repair.controller.RepairController.ItemInput;
import ma.repairflow.repair.controller.TrackingController.Outcome;
import ma.repairflow.repair.dao.Database;
import ma.repairflow.repair.exception.ValidationException;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;

/** Test complet sur MySQL : mvn test -Ddb.test=true (ajoute un dossier de test à la base). */
@EnabledIfSystemProperty(named = "db.test", matches = "true")
class RepairDatabaseTest {

    @Test
    void createSearchUpdateAndTrack() {
        Database database = new Database(Config.databaseUrl(), Config.get("DB_USER"), Config.get("DB_PASSWORD"));
        String owner = "Test " + System.nanoTime();
        RepairModule module = RepairModule.create(database, owner, "Atelier Test", "Casablanca", "ATLAS");

        long id = module.form().save("Lina Amrani", "0600000148", List.of(
                new ItemInput("Téléphone", "Écran fissuré", "360"),
                new ItemInput("Tablette", "Port de charge", "180")), "200");

        RepairOrder order = module.details().order(id);
        assertEquals("340.00", order.getRemaining().toPlainString());
        assertEquals(1, module.list().search("amrani", RepairStatus.EN_COURS, null).size());
        assertEquals(1, module.list().search("06 00 00 01", null, null).size());
        assertEquals(0, module.list().search("RF-9999999", null, null).size());

        long first = order.getItems().get(0).getId();
        module.details().changeStatus(first, RepairStatus.BLOQUE);
        assertEquals(RepairStatus.BLOQUE, module.details().order(id).getStatus());
        assertEquals(3, module.details().history(id).size());

        RepairModule other = RepairModule.create(database, "Autre", "Atelier Test", "Casablanca", "ATLAS");
        assertThrows(ValidationException.class,
                () -> other.details().changeStatus(first, RepairStatus.TERMINE));
        assertThrows(ValidationException.class,
                () -> module.form().save("A", "0600000148", List.of(new ItemInput("Autre", "x", "10")), "11"));

        String code = module.details().trackingCode(id);
        assertEquals(Outcome.FOUND, module.tracking().search(code.toLowerCase()).outcome());
        assertEquals(Outcome.INVALID_CODE, module.tracking().search("ATLAS-ABC").outcome());
    }
}
