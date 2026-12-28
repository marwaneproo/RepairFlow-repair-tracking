package ma.repairflow.repair.view;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import ma.repairflow.repair.controller.RepairController;
import ma.repairflow.repair.controller.RepairController.ItemInput;
import ma.repairflow.repair.exception.ValidationException;
import ma.repairflow.repair.validation.RepairValidator;

/** Maquette 3 : nouvelle réparation. */
public class RepairFormView extends Page {

    private static final String[] TYPES = { "Téléphone", "Tablette", "Ordinateur portable", "Ordinateur de bureau",
            "Montre connectée", "Console de jeux", "Autre" };

    /** Champs d'un appareil. */
    private record Row(JComboBox<String> type, JTextField cause, JTextField cost) {
    }

    private final JTextField name = Ui.field("Nom et prénom du client");
    private final JTextField phone = Ui.field("06 00 00 00 00");
    private final JTextField advance = Ui.field("0,00 DH");
    private final List<Row> rows = new ArrayList<>();
    private final JPanel devices = Ui.transparent(new JPanel(new java.awt.BorderLayout()));
    private final FinancePanel finance = new FinancePanel();
    private final DocumentListener totals = new DocumentListener() {
        @Override
        public void insertUpdate(DocumentEvent e) {
            updateTotals();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            updateTotals();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            updateTotals();
        }
    };

    public RepairFormView(MainFrame frame, RepairController controller) {
        super("Réparations / Nouveau dossier");
        advance.getDocument().addDocumentListener(totals);
        addRow();

        JPanel client = Ui.transparent(new JPanel(new GridLayout(1, 2, 16, 0)));
        client.add(Ui.labelled("Nom complet", name));
        client.add(Ui.labelled("Téléphone", phone));

        advance.setPreferredSize(new Dimension(220, advance.getPreferredSize().height));
        JPanel payment = Ui.between(Ui.row(0, Ui.labelled("3 · Avance reçue", advance)),
                Ui.muted("Saisissez uniquement une somme reçue."));

        JPanel main = Ui.column(16,
                Ui.card(Ui.column(16, Ui.heading("1 · Informations client"), client)),
                Ui.card(Ui.column(16,
                        Ui.between(Ui.heading("2 · Appareils"),
                                Ui.secondaryButton("+ Ajouter un appareil", this::addRow)),
                        devices)),
                Ui.card(payment));

        JButton save = Ui.primaryButton("Enregistrer la réparation", () -> frame.run(() -> {
            List<ItemInput> inputs = rows.stream().map(r -> new ItemInput(
                    (String) r.type().getSelectedItem(), r.cause().getText(), r.cost().getText())).toList();
            frame.showSaved(controller.save(name.getText(), phone.getText(), inputs, advance.getText()));
        }));
        JPanel actions = Ui.between(new JPanel() {
            {
                setOpaque(false);
            }
        }, Ui.row(16, Ui.secondaryButton("Annuler", frame::showList), save));

        add(Ui.column(20,
                title("Nouvelle réparation", "Ajoutez les informations client, puis renseignez chaque appareil."),
                Ui.withSide(main, finance), actions), java.awt.BorderLayout.NORTH);
        updateTotals();
    }

    private void addRow() {
        Row row = new Row(Ui.combo(new JComboBox<>(TYPES)), Ui.field("Décrivez la panne"), Ui.field("0,00 DH"));
        row.cost().getDocument().addDocumentListener(totals);
        rows.add(row);
        drawRows();
    }

    private void drawRows() {
        List<java.awt.Component> blocks = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            if (i > 0) {
                blocks.add(Ui.separator());
            }
            javax.swing.JLabel number = Ui.label(String.format("APPAREIL %02d", i + 1), Font.BOLD, 11, Ui.BLUE);
            JPanel header = Ui.between(number, new javax.swing.JLabel());
            if (rows.size() > 1) {
                JButton remove = Ui.secondaryButton("Retirer", () -> {
                    rows.remove(row);
                    drawRows();
                });
                remove.setMargin(new Insets(2, 10, 2, 10));
                header = Ui.between(number, remove);
            }
            blocks.add(header);
            blocks.add(fields(row));
        }
        devices.removeAll();
        devices.add(Ui.column(12, blocks.toArray(java.awt.Component[]::new)));
        updateTotals();
        revalidate();
        repaint();
    }

    private static JPanel fields(Row row) {
        JPanel panel = Ui.transparent(new JPanel(new GridBagLayout()));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        JComponent[] parts = { Ui.labelled("Type d’appareil", row.type()),
                Ui.labelled("Cause de réparation", row.cause()), Ui.labelled("Coût individuel", row.cost()) };
        int[] widths = { 180, 260, 140 };
        for (int i = 0; i < parts.length; i++) {
            parts[i].setPreferredSize(new Dimension(widths[i], 62));
            c.weightx = widths[i];
            c.insets = new Insets(0, 0, 0, i < 2 ? 12 : 0);
            panel.add(parts[i], c);
        }
        return panel;
    }

    /** Recalcule le résumé pendant la saisie ; un montant incomplet compte pour zéro. */
    private void updateTotals() {
        finance.show(rows.stream().map(r -> amountOrZero(r.cost())).toList(), amountOrZero(advance));
    }

    private static BigDecimal amountOrZero(JTextField field) {
        try {
            return RepairValidator.amount(field.getText(), "Montant");
        } catch (ValidationException e) {
            return BigDecimal.ZERO;
        }
    }
}
