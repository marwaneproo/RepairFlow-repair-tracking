package ma.repairflow.repair;

import javax.swing.SwingUtilities;

import ma.repairflow.repair.view.TrackingFrame;
import ma.repairflow.repair.view.Ui;

/** Point d'entrée du suivi public (client, sans compte). */
public class TrackingApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.install();
            RepairModule module = RepairModule.start();
            if (module != null) {
                new TrackingFrame(module).setVisible(true);
            }
        });
    }
}
