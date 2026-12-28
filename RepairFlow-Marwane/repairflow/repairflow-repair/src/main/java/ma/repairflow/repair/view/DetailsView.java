package ma.repairflow.repair.view;

import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import ma.repairflow.repair.RepairModule;
import ma.repairflow.repair.model.RepairItem;
import ma.repairflow.repair.model.RepairOrder;

/** Maquette 4 : fiche d'un dossier. */
public class DetailsView extends Page {

    public DetailsView(MainFrame frame, RepairModule module, long orderId) {
        this(frame, module, module.details().order(orderId));
    }

    private DetailsView(MainFrame frame, RepairModule module, RepairOrder order) {
        super("Réparations / " + order.getReference(),
                title("Dossier " + order.getReference(), order.getClientName() + " · " + module.workshopName()
                        + " · " + order.getOwnerName()),
                tabs(frame, order, false),
                banner(order),
                Ui.withSide(Ui.column(16, devices(frame, order),
                        Ui.card(Ui.column(14, Ui.heading("Client associé"),
                                Ui.between(Ui.label(order.getClientName(), Font.BOLD, 14, Ui.TEXT),
                                        Ui.muted(order.getPhone()))))),
                        new FinancePanel(order)));
    }

    /** Onglets communs avec l'historique. */
    static JPanel tabs(MainFrame frame, RepairOrder order, boolean history) {
        Runnable overview = () -> frame.showDetails(order.getId());
        Runnable journal = () -> frame.showHistory(order.getId());
        return Ui.row(14,
                history ? Ui.secondaryButton("Vue d’ensemble", overview)
                        : Ui.primaryButton("Vue d’ensemble", overview),
                history ? Ui.primaryButton("Historique", journal) : Ui.secondaryButton("Historique", journal),
                Ui.muted("Dossier créé le " + order.getCreatedAt().format(Ui.SHORT_DATE)));
    }

    private static Ui.Card banner(RepairOrder order) {
        return new Ui.Card(Ui.SOFT_BLUE, Ui.SOFT_BLUE, 16, Ui.row(20,
                Ui.label("ÉTAT GÉNÉRAL DU DOSSIER", Font.BOLD, 12, Ui.DARK_BLUE),
                new Ui.Badge(order.getStatus()),
                Ui.muted("Issu des états des appareils.")));
    }

    private static Ui.Card devices(MainFrame frame, RepairOrder order) {
        List<java.awt.Component> lines = new ArrayList<>();
        lines.add(Ui.heading("Appareils du dossier"));
        lines.add(Ui.muted("Les états ci-dessous s’appliquent à chaque appareil."));
        for (RepairItem item : order.getItems()) {
            lines.add(Ui.separator());
            lines.add(Ui.between(
                    Ui.column(4, Ui.label("APPAREIL " + item.getNumber(), Font.BOLD, 11, Ui.BLUE),
                            Ui.label(item.getDevice().getType(), Font.BOLD, 15, Ui.TEXT),
                            Ui.muted(item.getCause() + " · " + Ui.money(item.getCost()))),
                    Ui.row(16, new Ui.Badge(item.getStatus()),
                            Ui.secondaryButton("Modifier l’état", () -> frame.showStatus(item.getId())))));
        }
        return Ui.card(Ui.column(14, lines.toArray(java.awt.Component[]::new)));
    }
}
