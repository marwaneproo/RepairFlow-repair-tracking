package ma.repairflow.repair.view;

import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JPanel;

import ma.repairflow.repair.RepairModule;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;

/** Maquette 1 : tableau des réparations. */
public class OverviewView extends Page {

    private static final int RECENT = 6;

    public OverviewView(MainFrame frame, RepairModule module) {
        this(frame, module, module.list().all());
    }

    private OverviewView(MainFrame frame, RepairModule module, List<RepairOrder> orders) {
        super("Réparations / Vue d’ensemble",
                Ui.between(title("Mes réparations", module.workshopName() + " · " + module.workshopCity()
                        + "  /  Vue d’ensemble de vos dossiers."),
                        Ui.primaryButton("+ Nouvelle réparation", frame::showForm)),
                counters(orders),
                Ui.between(Ui.column(4, Ui.heading("Réparations récentes"),
                        Ui.muted("Les derniers dossiers enregistrés à l’atelier.")),
                        Ui.secondaryButton("Voir tous les dossiers", frame::showList)),
                orders.isEmpty()
                        ? Ui.card(Ui.muted("Aucun dossier pour le moment. Créez votre première réparation."))
                        : RepairTable.create(orders.stream().limit(RECENT).toList(), frame::showDetails));
    }

    private static JPanel counters(List<RepairOrder> orders) {
        long inProgress = count(orders, RepairStatus.EN_COURS);
        long blocked = count(orders, RepairStatus.BLOQUE);
        long done = count(orders, RepairStatus.TERMINE);
        JPanel panel = Ui.transparent(new JPanel(new GridLayout(1, 4, 16, 0)));
        panel.add(counter("Dossiers ouverts", inProgress + blocked + done, "Dossiers suivis"));
        panel.add(counter("En cours", inProgress, "État général : en cours"));
        panel.add(counter("Bloqués", blocked, "Dossiers à examiner"));
        panel.add(counter("Terminés", done, "État général : terminé"));
        return panel;
    }

    private static long count(List<RepairOrder> orders, RepairStatus status) {
        return orders.stream().filter(o -> o.getStatus() == status).count();
    }

    private static Ui.Card counter(String title, long value, String hint) {
        return Ui.card(Ui.column(8, Ui.label(title, Font.BOLD, 13, Ui.MUTED),
                Ui.label(String.valueOf(value), Font.BOLD, 30, Ui.TEXT), Ui.muted(hint)));
    }
}
