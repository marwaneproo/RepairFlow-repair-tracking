package ma.repairflow.repair.view;

import java.awt.Font;

import ma.repairflow.repair.controller.RepairDetailsController;
import ma.repairflow.repair.model.RepairOrder;

/** Maquette 7 : dossier enregistré. */
public class SavedView extends Page {

    public SavedView(MainFrame frame, RepairDetailsController controller, long orderId) {
        this(frame, controller.order(orderId), controller.trackingCode(orderId));
    }

    private SavedView(MainFrame frame, RepairOrder order, String code) {
        super("Réparations / Dossier enregistré",
                title("Réparation enregistrée",
                        "Le dossier " + order.getReference() + " est rattaché à " + order.getOwnerName() + "."),
                Ui.withSide(Ui.card(Ui.column(16,
                        Ui.row(0, savedBadge()),
                        Ui.heading("Code de suivi généré"),
                        Ui.muted("Le client consulte l’état du dossier avec ce code, sans compte ni mot de passe."),
                        new Ui.Card(Ui.SOFT_BLUE, Ui.SOFT_BLUE, 20, Ui.column(8,
                                Ui.label("CODE DE SUIVI", Font.BOLD, 11, Ui.DARK_BLUE),
                                Ui.label(code, Font.BOLD, 36, Ui.DARK_BLUE))),
                        Ui.row(12, Ui.primaryButton("Voir le dossier", () -> frame.showDetails(order.getId())),
                                Ui.secondaryButton("Retour à la liste", frame::showList)))),
                        new FinancePanel(order)));
    }

    private static Ui.Badge savedBadge() {
        Ui.Badge badge = new Ui.Badge();
        badge.colors(new java.awt.Color(0xE9F8EF), new java.awt.Color(0x176544));
        badge.setText("Dossier enregistré");
        return badge;
    }
}
