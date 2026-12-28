package ma.repairflow.repair.validation;

import java.math.BigDecimal;
import java.math.RoundingMode;

import ma.repairflow.repair.exception.ValidationException;

/** Contrôles de saisie du formulaire. */
public final class RepairValidator {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000");

    private RepairValidator() {
    }

    public static String name(String value) {
        String name = text(value, "Le nom complet");
        if (name.length() > 100) {
            throw new ValidationException("Le nom complet est trop long (100 caractères maximum).");
        }
        return name;
    }

    public static String phone(String value) {
        String digits = value == null ? "" : value.replaceAll("[ .-]", "");
        if (!digits.matches("0\\d{9}")) {
            throw new ValidationException("Le téléphone doit contenir 10 chiffres et commencer par 0.");
        }
        return digits.replaceAll("(\\d{2})(?=\\d)", "$1 ");
    }

    public static String text(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " est obligatoire.");
        }
        if (value.trim().length() > 255) {
            throw new ValidationException(field + " est trop long (255 caractères maximum).");
        }
        return value.trim();
    }

    /** Accepte "360", "360,50" ou "360.50 DH". */
    public static BigDecimal amount(String value, String field) {
        String clean = value == null ? "" : value.replace("DH", "").replaceAll("[\\s\\u00a0\\u202f]", "").replace(',', '.');
        if (!clean.matches("\\d{1,7}(\\.\\d{1,2})?")) {
            throw new ValidationException(field + " doit être un montant positif (exemple : 360,00).");
        }
        BigDecimal amount = new BigDecimal(clean).setScale(2, RoundingMode.UNNECESSARY);
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new ValidationException(field + " est trop élevé.");
        }
        return amount;
    }
}
