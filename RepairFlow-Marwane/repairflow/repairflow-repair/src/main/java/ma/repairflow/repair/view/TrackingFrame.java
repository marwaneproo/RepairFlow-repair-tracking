package ma.repairflow.repair.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import ma.repairflow.repair.RepairModule;
import ma.repairflow.repair.controller.TrackingController.Outcome;
import ma.repairflow.repair.controller.TrackingController.Result;
import ma.repairflow.repair.exception.DatabaseException;

/** Maquettes 8 à 11 : suivi public par code. */
public class TrackingFrame extends JFrame {

    private final RepairModule module;
    private final JPanel body = Ui.transparent(new JPanel(new BorderLayout()));

    public TrackingFrame(RepairModule module) {
        super("RepairFlow - Suivi public");
        this.module = module;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Ui.BACKGROUND);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.weighty = 1;
        c.weightx = 1;
        c.insets = new java.awt.Insets(70, 20, 30, 20);
        JPanel column = Ui.column(18, hero(), body);
        column.setPreferredSize(new Dimension(880, 640));
        center.add(column, c);

        JScrollPane scroll = new JScrollPane(center);
        scroll.setBorder(null);
        add(header(), BorderLayout.NORTH);
        add(scroll);
        setSize(1440, 860);
        setMinimumSize(new Dimension(960, 650));
        setLocationRelativeTo(null);
        showSearch("", null);
    }

    private JPanel header() {
        JLabel logo = Ui.label("RepairFlow", Font.BOLD, 19, Color.WHITE);
        logo.setIcon(Icons.of(Icons.Shape.LOGO, Color.WHITE));
        logo.setIconTextGap(10);
        JPanel bar = Ui.between(logo, Ui.label("SUIVI PUBLIC  /  " + module.workshopName().toUpperCase(Ui.FRENCH),
                Font.BOLD, 11, Ui.SIDEBAR_TEXT));
        bar.setOpaque(true);
        bar.setBackground(Ui.NAVY);
        bar.setBorder(BorderFactory.createEmptyBorder(0, 48, 0, 48));
        bar.setPreferredSize(new Dimension(0, 66));
        return bar;
    }

    private Ui.Card hero() {
        return new Ui.Card(Ui.NAVY, Ui.NAVY, 32, Ui.column(14,
                Ui.label("SERVICE CLIENT · " + module.workshopName().toUpperCase(Ui.FRENCH), Font.BOLD, 11,
                        Ui.SIDEBAR_TEXT),
                Ui.label("Suivre ma réparation", Font.BOLD, 36, Color.WHITE),
                Ui.label("Consultez l’état de votre réparation avec votre code de suivi.", Font.PLAIN, 14,
                        Ui.SIDEBAR_TEXT)));
    }

    private void showSearch(String input, Outcome outcome) {
        RoundField code = Ui.field("Saisir votre code");
        code.setText(input);
        code.setError(outcome == Outcome.INVALID_CODE);
        Runnable submit = () -> search(code.getText());
        code.addActionListener(e -> submit.run());
        JButton consult = Ui.primaryButton("Consulter le suivi", submit);

        JPanel line = Ui.transparent(new JPanel(new BorderLayout(14, 0)));
        line.add(code);
        line.add(consult, BorderLayout.EAST);

        JPanel form = Ui.column(10,
                Ui.heading("Rechercher ma réparation"),
                Ui.muted("Utilisez le code communiqué lors de l’enregistrement de votre dossier."),
                Ui.labelled("Code de suivi", line));
        if (outcome == Outcome.INVALID_CODE) {
            form = Ui.column(10, form,
                    Ui.label("Vérifiez le champ renseigné.", Font.PLAIN, 13, Ui.RED),
                    Ui.note(Ui.SOFT_RED, Ui.RED, "Code non reconnu",
                            "Vérifiez le code fourni par l’atelier et réessayez.", Ui.RED));
        } else if (outcome == Outcome.NOT_FOUND) {
            form = Ui.column(10, form, Ui.note(Ui.SOFT_BLUE, Ui.DARK_BLUE, "Aucune réparation trouvée",
                    "Vérifiez le code saisi. Si le problème persiste, contactez votre atelier.", Ui.TEXT));
        }
        display(Ui.card(form), "Où trouver mon code ?",
                "Le code est communiqué par l’atelier à l’enregistrement. Aucun compte n’est nécessaire.");
    }

    private void showResult(Result result) {
        JPanel content = Ui.column(16,
                Ui.between(Ui.column(4, Ui.label("CODE DE SUIVI", Font.BOLD, 11, Ui.BLUE),
                        Ui.label(result.code(), Font.BOLD, 30, Ui.TEXT)), new Ui.Badge(result.status())),
                Ui.separator(),
                Ui.label("État de votre réparation", Font.BOLD, 15, Ui.TEXT),
                Ui.muted(result.status().message()),
                Ui.row(0, Ui.secondaryButton("Rechercher un autre code", () -> showSearch("", null))));
        display(Ui.card(content), "Une question sur votre réparation ?",
                "Contactez votre atelier et munissez-vous du code de suivi.");
    }

    private void search(String input) {
        try {
            Result result = module.tracking().search(input);
            if (result.outcome() == Outcome.FOUND) {
                showResult(result);
            } else {
                showSearch(input, result.outcome());
            }
        } catch (DatabaseException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Le suivi est momentanément indisponible. Réessayez plus tard.");
        }
    }

    private void display(Ui.Card main, String helpTitle, String helpText) {
        body.removeAll();
        body.add(Ui.top(Ui.column(18, main,
                Ui.card(Ui.column(10, Ui.label(helpTitle, Font.BOLD, 15, Ui.TEXT), Ui.muted(helpText))))));
        body.revalidate();
        body.repaint();
    }
}
