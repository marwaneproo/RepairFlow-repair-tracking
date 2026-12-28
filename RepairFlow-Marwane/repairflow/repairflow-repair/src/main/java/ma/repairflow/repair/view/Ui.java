package ma.repairflow.repair.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicComboBoxUI;

import ma.repairflow.repair.model.RepairStatus;

/** Couleurs, polices et petits composants communs à tous les écrans. */
public final class Ui {

    public static final Color NAVY = new Color(0x162142);
    public static final Color NAVY_ACTIVE = new Color(0x2A4080);
    public static final Color BLUE = new Color(0x3157D5);
    public static final Color BACKGROUND = new Color(0xF5F7FB);
    public static final Color BORDER = new Color(0xE2E6EF);
    public static final Color TEXT = new Color(0x171F33);
    public static final Color MUTED = new Color(0x6B7489);
    public static final Color SOFT_BLUE = new Color(0xEEF2FE);
    public static final Color DARK_BLUE = new Color(0x243F99);
    public static final Color RED = new Color(0xA52C38);
    public static final Color SOFT_RED = new Color(0xFCECEE);
    public static final Color SIDEBAR_TEXT = new Color(0xB9C5E4);

    public static final Locale FRENCH = Locale.FRANCE;
    public static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("d MMM yyyy", FRENCH);

    private Ui() {
    }

    private static final Font REGULAR = load("/fonts/Inter-Regular.otf");
    private static final Font BOLD = load("/fonts/Inter-Bold.otf");

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            System.err.println("Apparence par défaut conservée : " + e.getMessage());
        }
        for (String key : new String[] { "Label.font", "Button.font", "TextField.font", "ComboBox.font",
                "Table.font", "OptionPane.messageFont", "OptionPane.buttonFont" }) {
            UIManager.put(key, new FontUIResource(font(Font.PLAIN, 14)));
        }
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", SOFT_BLUE);
        UIManager.put("ComboBox.selectionForeground", TEXT);
    }

    private static Font load(String resource) {
        try (InputStream input = Ui.class.getResourceAsStream(resource)) {
            return Font.createFont(Font.TRUETYPE_FONT, input);
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Police illisible : " + resource, e);
        }
    }

    public static Font font(int style, int size) {
        return (style == Font.BOLD ? BOLD : REGULAR).deriveFont((float) size);
    }

    public static String money(BigDecimal amount) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(FRENCH);
        symbols.setGroupingSeparator(' ');
        return new DecimalFormat("#,##0.00", symbols).format(amount) + " DH";
    }

    // ---------- textes ----------

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        // les textes saisis par l'utilisateur ne sont jamais interprétés comme du HTML
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    public static JLabel text(String text) {
        return label(text, Font.PLAIN, 14, TEXT);
    }

    public static JLabel muted(String text) {
        return label(text, Font.PLAIN, 13, MUTED);
    }

    public static JLabel bold(String text) {
        return label(text, Font.BOLD, 13, TEXT);
    }

    public static JLabel heading(String text) {
        return label(text, Font.BOLD, 18, TEXT);
    }

    // ---------- boutons et champs ----------

    public static RoundButton primaryButton(String text, Runnable action) {
        return new RoundButton(text, BLUE, Color.WHITE, BLUE, action);
    }

    public static RoundButton secondaryButton(String text, Runnable action) {
        return new RoundButton(text, Color.WHITE, BLUE, BORDER, action);
    }

    public static RoundField field(String placeholder) {
        return new RoundField(placeholder);
    }

    public static <T> JComboBox<T> combo(JComboBox<T> combo) {
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton(Icons.of(Icons.Shape.CHEVRON, MUTED));
                arrow.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                arrow.setContentAreaFilled(false);
                arrow.setFocusable(false);
                return arrow;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focused) {
                g.setColor(Color.WHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT);
        combo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(0, 8, 0, 0)));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 40));
        return combo;
    }

    /** Titre au-dessus d'un champ. */
    public static JPanel labelled(String title, JComponent field) {
        return column(6, bold(title), field);
    }

    // ---------- mise en page ----------

    /** Empile les composants sur toute la largeur. */
    public static JPanel column(int gap, Component... children) {
        JPanel panel = transparent(new JPanel(new GridBagLayout()));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < children.length; i++) {
            c.gridy = i;
            c.insets = new Insets(i == 0 ? 0 : gap, 0, 0, 0);
            panel.add(children[i], c);
        }
        return panel;
    }

    /** Aligne les composants à gauche, à leur taille naturelle. */
    public static JPanel row(int gap, Component... children) {
        JPanel panel = transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)));
        for (int i = 0; i < children.length; i++) {
            if (i > 0) {
                panel.add(javax.swing.Box.createHorizontalStrut(gap));
            }
            panel.add(children[i]);
        }
        return panel;
    }

    /** Un composant à gauche, un autre à droite, centrés verticalement. */
    public static JPanel between(Component left, Component right) {
        JPanel panel = transparent(new JPanel(new BorderLayout(16, 0)));
        panel.add(left, BorderLayout.CENTER);
        JPanel holder = transparent(new JPanel(new GridBagLayout()));
        holder.add(right);
        panel.add(holder, BorderLayout.EAST);
        return panel;
    }

    /** Contenu principal à gauche et colonne fixe à droite. */
    public static JPanel withSide(Component main, Component side) {
        JPanel panel = transparent(new JPanel(new BorderLayout(20, 0)));
        panel.add(top(main), BorderLayout.CENTER);
        JPanel holder = top(side);
        holder.setPreferredSize(new Dimension(320, side.getPreferredSize().height));
        panel.add(holder, BorderLayout.EAST);
        return panel;
    }

    public static JPanel top(Component component) {
        JPanel panel = transparent(new JPanel(new BorderLayout()));
        panel.add(component, BorderLayout.NORTH);
        return panel;
    }

    public static <T extends JComponent> T transparent(T component) {
        component.setOpaque(false);
        return component;
    }

    public static JSeparator separator() {
        JSeparator separator = new JSeparator();
        separator.setForeground(BORDER);
        return separator;
    }

    /** Bloc arrondi coloré. */
    public static class Card extends JPanel {
        private final Color fill;
        private final Color line;

        public Card(Color fill, Color line, int padding, Component content) {
            super(new BorderLayout());
            this.fill = fill;
            this.line = line;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
            add(content);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(line);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
        }
    }

    public static Card card(Component content) {
        return new Card(Color.WHITE, BORDER, 20, content);
    }

    public static Card note(Color fill, Color titleColor, String title, String message, Color messageColor) {
        return new Card(fill, fill, 14, column(8, label(title, Font.BOLD, 13, titleColor),
                label(message, Font.PLAIN, 14, messageColor)));
    }

    /** Pastille d'état. */
    public static class Badge extends JLabel {
        private Color fill;

        public Badge() {
            setFont(font(Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(5, 22, 5, 10));
        }

        public Badge(RepairStatus status) {
            this();
            show(status);
        }

        public void show(RepairStatus status) {
            switch (status) {
                case EN_COURS -> colors(SOFT_BLUE, DARK_BLUE);
                case BLOQUE -> colors(new Color(0xFFF4DE), new Color(0x805212));
                case TERMINE -> colors(new Color(0xE9F8EF), new Color(0x176544));
                case LIVRE -> colors(new Color(0xF0F2F6), TEXT);
                case ANNULE -> colors(SOFT_RED, RED);
            }
            setText(status.label());
        }

        public void colors(Color background, Color foreground) {
            fill = background;
            setForeground(foreground);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.setColor(getForeground());
            g2.fillOval(10, getHeight() / 2 - 3, 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }
}
