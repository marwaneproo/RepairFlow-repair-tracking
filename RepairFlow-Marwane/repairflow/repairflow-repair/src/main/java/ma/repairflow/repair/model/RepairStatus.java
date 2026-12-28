package ma.repairflow.repair.model;

import java.util.List;

public enum RepairStatus {
    EN_COURS("En cours", "Votre réparation est en cours."),
    BLOQUE("Bloqué", "Votre réparation est bloquée."),
    TERMINE("Terminé", "Votre réparation est terminée."),
    LIVRE("Livré", "Votre réparation a été livrée."),
    ANNULE("Annulé", "Votre réparation a été annulée.");

    private final String label;
    private final String message;

    RepairStatus(String label, String message) {
        this.label = label;
        this.message = message;
    }

    public String label() {
        return label;
    }

    public String message() {
        return message;
    }

    @Override
    public String toString() {
        return label;
    }

    /** État du dossier : Bloqué > En cours > Terminé > Livré ; Annulé si tout est annulé. */
    public static RepairStatus overall(List<RepairStatus> statuses) {
        for (RepairStatus candidate : new RepairStatus[] { BLOQUE, EN_COURS, TERMINE, LIVRE }) {
            if (statuses.contains(candidate)) {
                return candidate;
            }
        }
        return ANNULE;
    }
}
