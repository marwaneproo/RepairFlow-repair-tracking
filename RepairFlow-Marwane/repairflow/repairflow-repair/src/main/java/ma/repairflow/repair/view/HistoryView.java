package ma.repairflow.repair.view;

import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;

import ma.repairflow.repair.controller.RepairDetailsController;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatusHistory;

/** Maquette 6 : historique d'un dossier. */
public class HistoryView extends Page {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Ui.FRENCH);
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    public HistoryView(MainFrame frame, RepairDetailsController controller, long orderId) {
        this(frame, controller.order(orderId), controller.history(orderId));
    }

    private HistoryView(MainFrame frame, RepairOrder order, List<RepairStatusHistory> events) {
        super("Réparations / " + order.getReference() + " / Historique",
                title("Historique du dossier",
                        order.getReference() + " · " + order.getClientName() + " · Événements enregistrés"),
                DetailsView.tabs(frame, order, true),
                timeline(events),
                Ui.note(Ui.SOFT_BLUE, Ui.DARK_BLUE, "Lecture du journal",
                        "Cette chronologie illustre les événements observés, pas les transitions autorisées.",
                        Ui.TEXT));
    }

    private static Ui.Card timeline(List<RepairStatusHistory> events) {
        List<java.awt.Component> lines = new ArrayList<>();
        lines.add(Ui.heading("Chronologie"));
        LocalDate day = null;
        for (RepairStatusHistory event : events) {
            if (!event.time().toLocalDate().equals(day)) {
                day = event.time().toLocalDate();
                String text = day.format(DAY);
                lines.add(Ui.muted(Character.toUpperCase(text.charAt(0)) + text.substring(1)));
            }
            lines.add(Ui.separator());
            JLabel hour = Ui.label(event.time().format(HOUR), Font.BOLD, 13, Ui.BLUE);
            hour.setPreferredSize(new Dimension(70, 20));
            lines.add(Ui.between(
                    Ui.row(12, hour, Ui.column(4, Ui.label(event.title(), Font.BOLD, 15, Ui.TEXT),
                            Ui.muted(event.detail()))),
                    event.status() == null ? new JLabel() : new Ui.Badge(event.status())));
        }
        return Ui.card(Ui.column(14, lines.toArray(java.awt.Component[]::new)));
    }
}
