package ma.repairflow.repair;

import static ma.repairflow.repair.model.RepairStatus.ANNULE;
import static ma.repairflow.repair.model.RepairStatus.BLOQUE;
import static ma.repairflow.repair.model.RepairStatus.EN_COURS;
import static ma.repairflow.repair.model.RepairStatus.LIVRE;
import static ma.repairflow.repair.model.RepairStatus.TERMINE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import ma.repairflow.repair.exception.ValidationException;
import ma.repairflow.repair.model.RepairStatus;
import ma.repairflow.repair.validation.RepairValidator;

class RepairRulesTest {
    

    @Test
    void overallStatusFollowsPriority() {
        assertEquals(BLOQUE, RepairStatus.overall(List.of(EN_COURS, BLOQUE)));
        assertEquals(EN_COURS, RepairStatus.overall(List.of(EN_COURS, TERMINE)));
        assertEquals(TERMINE, RepairStatus.overall(List.of(LIVRE, TERMINE, ANNULE)));
        assertEquals(ANNULE, RepairStatus.overall(List.of(ANNULE, ANNULE)));
    }

    @Test
    void inputsAreChecked() {
        assertEquals(new BigDecimal("360.50"), RepairValidator.amount("360,50 DH", "Coût"));
        assertEquals("06 00 00 01 48", RepairValidator.phone("0600000148"));
        assertThrows(ValidationException.class, () -> RepairValidator.amount("-5", "Coût"));
        assertThrows(ValidationException.class, () -> RepairValidator.phone("123"));
        assertThrows(ValidationException.class, () -> RepairValidator.name("  "));
    }
}
