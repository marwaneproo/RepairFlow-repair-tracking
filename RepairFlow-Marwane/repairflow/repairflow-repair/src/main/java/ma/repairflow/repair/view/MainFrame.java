package ma.repairflow.repair.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import ma.repairflow.repair.RepairModule;
import ma.repairflow.repair.exception.DatabaseException;
import ma.repairflow.repair.exception.ValidationException;

/** Fenêtre du réparateur : menu latéral, barre du haut et écran courant. */
public class MainFrame extends JFrame {

    private final RepairModule module;
    private final JLabel breadcrumb = Ui.text("");
    private final JScrollPane content = new JScrollPane();

    public MainFrame(RepairModule module) {
        super("RepairFlow");
        this.module = module;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        content.setBorder(null);
        JPanel right = new JPanel(new BorderLayout());
        right.add(topBar(), BorderLayout.NORTH);
        right.add(content);
        add(sidebar(), BorderLayout.WEST);
        add(right);
        setSize(1440, 860);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);
        showOverview();
    }

    // ---------- navigation ----------

    public void showOverview() {
        show(() -> new OverviewView(this, module));
    }

    public void showList() {
        show(() -> new ListView(this, module.list()));
    }

    public void showForm() {
        show(() -> new RepairFormView(this, module.form()));
    }

    public void showSaved(long orderId) {
        show(() -> new SavedView(this, module.details(), orderId));
    }

    public void showDetails(long orderId) {
        show(() -> new DetailsView(this, module, orderId));
    }

    public void showHistory(long orderId) {
        show(() -> new HistoryView(this, module.details(), orderId));
    }

    public void showStatus(long itemId) {
        show(() -> new StatusView(this, module.details(), itemId));
    }

    void setBreadcrumb(String text) {
        breadcrumb.setText(text);
    }

    private void show(Supplier<Page> builder) {
        run(() -> {
            Page page = builder.get();
            setBreadcrumb(page.breadcrumb());
            content.setViewportView(page);
        });
    }

    /** Exécute une action et affiche les erreurs de façon compréhensible. */
    public void run(Runnable action) {
        try {
            action.run();
        } catch (ValidationException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Vérifiez la saisie", JOptionPane.WARNING_MESSAGE);
        } catch (DatabaseException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, e.getMessage() + "\nVérifiez que le conteneur MySQL est démarré.",
                    "Base de données", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- cadre ----------

    private JPanel sidebar() {
        JLabel logo = Ui.label("RepairFlow", Font.BOLD, 19, Color.WHITE);
        logo.setIcon(Icons.of(Icons.Shape.LOGO, Color.WHITE));
        logo.setIconTextGap(10);
        JLabel section = Ui.label("ESPACE DE TRAVAIL", Font.BOLD, 10, Ui.SIDEBAR_TEXT);

        RoundButton repairs = menu("Réparations", Icons.Shape.DIAMOND, this::showOverview);
        repairs.colors(Ui.NAVY_ACTIVE, Color.WHITE, Ui.NAVY_ACTIVE);

        JPanel top = Ui.column(6, logo, gap(18), section, repairs,
                menu("Clients", Icons.Shape.DOT, () -> otherModule("Clients")),
                menu("Gestion de caisse", Icons.Shape.LIST, () -> otherModule("Gestion de caisse")),
                menu("Prêts", Icons.Shape.ARROWS, () -> otherModule("Prêts")));

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Ui.NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 18, 14, 18));
        sidebar.setPreferredSize(new Dimension(232, 0));
        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(menu("Profil utilisateur", Icons.Shape.RING, () -> otherModule("Profil utilisateur")),
                BorderLayout.SOUTH);
        return sidebar;
    }

    private static java.awt.Component gap(int height) {
        return javax.swing.Box.createVerticalStrut(height);
    }

    private RoundButton menu(String text, Icons.Shape shape, Runnable action) {
        RoundButton button = new RoundButton(text, Ui.NAVY, Ui.SIDEBAR_TEXT, Ui.NAVY, action);
        button.setIcon(Icons.of(shape, Ui.SIDEBAR_TEXT));
        button.setFont(Ui.font(Font.PLAIN, 14));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(10);
        button.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 4));
        button.setPreferredSize(new Dimension(196, 40));
        return button;
    }

    private void otherModule(String name) {
        JOptionPane.showMessageDialog(this,
                "« " + name + " » est développé par un autre membre de l'équipe.\n"
                        + "Il sera disponible après l'intégration.",
                "RepairFlow", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel topBar() {
        JLabel avatar = new JLabel(Icons.of(Icons.Shape.USER, Ui.BLUE), SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(32, 32));
        JPanel user = Ui.row(10, new Ui.Card(Ui.SOFT_BLUE, Ui.SOFT_BLUE, 0, avatar),
                Ui.column(2, Ui.bold(module.userName()), Ui.muted("Réparateur")));
        JPanel left = Ui.row(12, Ui.muted("RepairFlow"), Ui.muted("/"), breadcrumb);
        JPanel centered = Ui.transparent(new JPanel(new java.awt.GridBagLayout()));
        java.awt.GridBagConstraints west = new java.awt.GridBagConstraints();
        west.weightx = 1;
        west.anchor = java.awt.GridBagConstraints.WEST;
        centered.add(left, west);
        JPanel bar = Ui.between(Ui.row(0, centered), user);
        centered.setPreferredSize(new Dimension(520, 44));
        bar.setOpaque(true);
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.BORDER),
                BorderFactory.createEmptyBorder(10, 32, 10, 32)));
        bar.setPreferredSize(new Dimension(0, 66));
        return bar;
    }
}
