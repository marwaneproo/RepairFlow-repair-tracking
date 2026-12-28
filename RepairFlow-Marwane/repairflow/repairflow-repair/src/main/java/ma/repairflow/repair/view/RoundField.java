package ma.repairflow.repair.view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JTextField;

/** Champ de saisie arrondi, avec texte d'aide et état d'erreur. */
public class RoundField extends JTextField {

    private final String placeholder;
    private boolean error;
    private Icon icon;

    public RoundField(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(Ui.font(Font.PLAIN, 14));
        setForeground(Ui.TEXT);
        setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
    }

    /** Icône dessinée à droite du champ. */
    public void setIcon(Icon icon) {
        this.icon = icon;
    }

    public void setError(boolean error) {
        this.error = error;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.smooth(g);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.setColor(error ? Ui.RED : isFocusOwner() ? Ui.BLUE : Ui.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();
        super.paintComponent(g);
        if (icon != null) {
            icon.paintIcon(this, g, getWidth() - icon.getIconWidth() - 12, (getHeight() - icon.getIconHeight()) / 2);
        }
        if (getText().isEmpty()) {
            Graphics2D text = (Graphics2D) g.create();
            text.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            text.setColor(Ui.MUTED);
            text.setFont(getFont());
            text.drawString(placeholder, getInsets().left, getBaseline(getWidth(), getHeight()));
            text.dispose();
        }
    }
}
