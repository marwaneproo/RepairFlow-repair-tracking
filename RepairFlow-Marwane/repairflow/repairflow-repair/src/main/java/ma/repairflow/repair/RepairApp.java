package ma.repairflow.repair;

import javax.swing.SwingUtilities;

import ma.repairflow.repair.view.MainFrame;
import ma.repairflow.repair.view.Ui;

/** Point d'entrée de l'espace réparateur. */
public class RepairApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.install();
            RepairModule module = RepairModule.start();
            if (module != null) {
                new MainFrame(module).setVisible(true);
            }
        });
    }
}
