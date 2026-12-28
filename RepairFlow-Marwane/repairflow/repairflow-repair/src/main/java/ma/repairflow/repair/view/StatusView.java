package ma.repairflow.repair.view;

import java.awt.Dimension;
import java.util.Arrays;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;

import ma.repairflow.repair.controller.RepairDetailsController;
import ma.repairflow.repair.model.RepairItem;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;

/** Maquette 5 : état d'un appareil. */
public class StatusView extends Page {

    public StatusView(MainFrame frame, RepairDetailsController controller, long itemId) {
        this(frame, controller, controller.orderOfItem(itemId), itemId);
    }

    private StatusView(MainFrame frame, RepairDetailsController controller, RepairOrder order, long itemId) {
        this(frame, controller, order,
                order.getItems().stream().filter(i -> i.getId() == itemId).findFirst().orElseThrow());
    }

    private StatusView(MainFrame frame, RepairDetailsController controller, RepairOrder order, RepairItem item) {
        super("Réparations / " + order.getReference() + " / Appareil " + item.getNumber(),
                title("État de l’appareil", "Dossier " + order.getReference() + "  /  Appareil "
                        + item.getNumber() + "  /  " + item.getDevice().getType()),
                Ui.withSide(form(frame, controller, order.getId(), item), reference()));
    }

    private static Ui.Card form(MainFrame frame, RepairDetailsController controller, long orderId,
            RepairItem item) {
        JComboBox<RepairStatus> choice = new JComboBox<>(Arrays.stream(RepairStatus.values())
                .filter(s -> s != item.getStatus()).toArray(RepairStatus[]::new));
        Ui.combo(choice);
        choice.setSelectedIndex(-1);
        choice.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list,
                        value == null ? "Sélectionner un état" : value, index, selected, focus);
            }
        });
        choice.setPreferredSize(new Dimension(370, 40));

        JButton save = Ui.primaryButton("Enregistrer l’état", () -> frame.run(() -> {
            controller.changeStatus(item.getId(), (RepairStatus) choice.getSelectedItem());
            frame.showDetails(orderId);
        }));
        save.setEnabled(false);
        choice.addActionListener(e -> save.setEnabled(choice.getSelectedItem() != null));

        return Ui.card(Ui.column(16,
                Ui.heading(item.getDevice().getType() + " · " + item.getCause()),
                Ui.between(Ui.muted("État actuel"), new Ui.Badge(item.getStatus())),
                Ui.separator(),
                Ui.labelled("Nouvel état", Ui.row(0, choice)),
                Ui.muted("Seul le réparateur qui a enregistré le dossier peut modifier les états."),
                Ui.between(new JLabel(), Ui.row(16,
                        Ui.secondaryButton("Annuler", () -> frame.showDetails(orderId)), save))));
    }

    private static Ui.Card reference() {
        return Ui.card(Ui.column(14,
                Ui.heading("États d’appareil"),
                Ui.column(2, Ui.muted("Référence des libellés,"), Ui.muted("sans ordre de transition imposé.")),
                Ui.row(0, new Ui.Badge(RepairStatus.EN_COURS)),
                Ui.row(0, new Ui.Badge(RepairStatus.BLOQUE)),
                Ui.row(0, new Ui.Badge(RepairStatus.TERMINE)),
                Ui.row(0, new Ui.Badge(RepairStatus.LIVRE)),
                Ui.row(0, new Ui.Badge(RepairStatus.ANNULE))));
    }
}
