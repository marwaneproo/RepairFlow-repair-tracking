package ma.repairflow.repair.view;

import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import ma.repairflow.repair.model.RepairItem;
import ma.repairflow.repair.model.RepairOrder;

/** Colonne « Résumé financier ». */
public class FinancePanel extends JPanel {

    public FinancePanel() {
        super(new java.awt.BorderLayout());
        setOpaque(false);
    }

    public FinancePanel(RepairOrder order) {
        this();
        show(order.getItems().stream().map(RepairItem::getCost).toList(), order.getAdvance());
    }

    public void show(List<BigDecimal> costs, BigDecimal advance) {
        BigDecimal total = costs.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        List<java.awt.Component> lines = new ArrayList<>();
        lines.add(Ui.heading("Résumé financier"));
        lines.add(Ui.muted("Les montants concernent le dossier entier."));
        lines.add(Ui.separator());
        for (int i = 0; i < costs.size(); i++) {
            lines.add(line(String.format("Appareil %02d", i + 1), costs.get(i)));
        }
        lines.add(Ui.separator());
        lines.add(line("Total des appareils", total));
        lines.add(line("Avance reçue", advance));
        lines.add(Ui.separator());
        lines.add(Ui.between(Ui.label("Reste à payer", Font.BOLD, 15, Ui.TEXT),
                Ui.label(Ui.money(total.subtract(advance)), Font.BOLD, 15, Ui.BLUE)));
        removeAll();
        add(Ui.card(Ui.column(14, lines.toArray(java.awt.Component[]::new))));
        revalidate();
        repaint();
    }

    private static JPanel line(String label, BigDecimal amount) {
        return Ui.between(Ui.muted(label), Ui.text(Ui.money(amount)));
    }
}
