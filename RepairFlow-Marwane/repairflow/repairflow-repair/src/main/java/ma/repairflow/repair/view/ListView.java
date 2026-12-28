package ma.repairflow.repair.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import ma.repairflow.repair.controller.RepairListController;
import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;

/** Maquettes 2 et 12 : tous les dossiers, filtres, pagination et aucun résultat. */
public class ListView extends Page {

    private static final int PAGE_SIZE = 7;
    private static final String[] PERIODS = { "Toutes les dates", "Aujourd’hui", "7 derniers jours",
            "30 derniers jours", "Cette année" };

    private final MainFrame frame;
    private final RepairListController controller;
    private final RoundField search = Ui.field("Référence, nom ou téléphone...");
    private final JComboBox<Object> status = new JComboBox<>();
    private final JComboBox<String> period = new JComboBox<>(PERIODS);
    private final JButton reset;
    private final JPanel results = Ui.transparent(new JPanel(new java.awt.BorderLayout()));
    private List<RepairOrder> found = List.of();
    private int page;

    public ListView(MainFrame frame, RepairListController controller) {
        super("Réparations / Tous les dossiers");
        this.frame = frame;
        this.controller = controller;

        DefaultComboBoxModel<Object> states = new DefaultComboBoxModel<>();
        states.addElement("Tous les états");
        for (RepairStatus value : RepairStatus.values()) {
            states.addElement(value);
        }
        status.setModel(states);
        search.setIcon(Icons.of(Icons.Shape.SEARCH, Ui.MUTED));
        Ui.combo(status);
        Ui.combo(period);
        reset = Ui.secondaryButton("Réinitialiser", this::clear);

        add(Ui.column(20,
                Ui.between(title("Tous les dossiers", "Recherchez un dossier par référence, nom ou numéro de téléphone."),
                        Ui.primaryButton("+ Nouvelle réparation", frame::showForm)),
                filters(), results), java.awt.BorderLayout.NORTH);

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                reload();
            }
        });
        status.addActionListener(e -> reload());
        period.addActionListener(e -> reload());
        reload();
    }

    private Ui.Card filters() {
        JPanel panel = Ui.transparent(new JPanel(new GridBagLayout()));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.SOUTH;
        c.insets = new Insets(0, 0, 0, 16);
        JComponent[] parts = { Ui.labelled("Rechercher", search), Ui.labelled("État général", status),
                Ui.labelled("Période", period) };
        double[] weights = { 2, 1.4, 1.4 };
        for (int i = 0; i < parts.length; i++) {
            c.weightx = weights[i];
            parts[i].setPreferredSize(new java.awt.Dimension((int) (weights[i] * 150), 66));
            panel.add(parts[i], c);
        }
        c.weightx = 0;
        panel.add(reset, c);
        return Ui.card(panel);
    }

    private void clear() {
        search.setText("");
        status.setSelectedIndex(0);
        period.setSelectedIndex(0);
    }

    private LocalDate since() {
        LocalDate today = LocalDate.now();
        return switch (period.getSelectedIndex()) {
            case 1 -> today;
            case 2 -> today.minusDays(6);
            case 3 -> today.minusDays(29);
            case 4 -> today.withDayOfYear(1);
            default -> null;
        };
    }

    private void reload() {
        frame.run(() -> {
            RepairStatus selected = status.getSelectedItem() instanceof RepairStatus value ? value : null;
            found = controller.search(search.getText(), selected, since());
            page = 0;
            render();
        });
    }

    private void render() {
        results.removeAll();
        reset.setVisible(!found.isEmpty());
        frame.setBreadcrumb(found.isEmpty() ? "Réparations / Aucun résultat" : breadcrumb());
        results.add(found.isEmpty() ? empty() : table());
        revalidate();
        repaint();
    }

    private JPanel table() {
        int first = page * PAGE_SIZE;
        int last = Math.min(first + PAGE_SIZE, found.size());
        int pages = (found.size() + PAGE_SIZE - 1) / PAGE_SIZE;

        JPanel pager = Ui.row(8);
        pager.add(pageButton("‹", page - 1, page > 0, false));
        // au plus 5 numéros autour de la page courante
        int start = Math.max(0, Math.min(page - 2, pages - 5));
        for (int i = start; i < Math.min(pages, start + 5); i++) {
            pager.add(pageButton(String.valueOf(i + 1), i, true, i == page));
        }
        pager.add(pageButton("›", page + 1, page < pages - 1, false));

        String total = found.size() + (found.size() > 1 ? " dossiers" : " dossier");
        return Ui.column(20,
                Ui.muted(total + " · Du plus récent au plus ancien"),
                RepairTable.create(found.subList(first, last), frame::showDetails),
                Ui.between(Ui.muted("Dossiers " + (first + 1) + " à " + last + " sur " + found.size()), pager));
    }

    private JButton pageButton(String text, int target, boolean enabled, boolean current) {
        Runnable action = () -> {
            page = target;
            render();
        };
        JButton button = current ? Ui.primaryButton(text, action) : Ui.secondaryButton(text, action);
        button.setMargin(new Insets(8, 14, 8, 14));
        button.setEnabled(enabled);
        return button;
    }

    private Ui.Card empty() {
        JLabel count = Ui.label("0 RÉSULTAT", java.awt.Font.BOLD, 11, Ui.BLUE);
        JLabel heading = Ui.heading("Aucun dossier ne correspond");
        JLabel hint = Ui.muted("Modifiez la recherche ou réinitialisez les filtres pour afficher les réparations.");
        count.setHorizontalAlignment(JLabel.CENTER);
        heading.setHorizontalAlignment(JLabel.CENTER);
        hint.setHorizontalAlignment(JLabel.CENTER);
        JPanel button = Ui.transparent(new JPanel());
        button.add(Ui.secondaryButton("Réinitialiser les filtres", this::clear));
        return new Ui.Card(java.awt.Color.WHITE, Ui.BORDER, 56, Ui.column(14, count, heading, hint, button));
    }
}
