package ma.repairflow.repair.view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Bouton arrondi des maquettes. */
public class RoundButton extends JButton {

    private Color fill;
    private Color line;
    private Color textColor;

    public RoundButton(String text, Color fill, Color textColor, Color line, Runnable action) {
        super(text);
        colors(fill, textColor, line);
        setFont(Ui.font(Font.BOLD, 13));
        setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addActionListener(event -> action.run());
    }

    public void colors(Color newFill, Color newText, Color newLine) {
        fill = newFill;
        textColor = newText;
        line = newLine;
        setForeground(newText);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setForeground(enabled ? textColor : Ui.MUTED);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.smooth(g);
        g2.setColor(isEnabled() ? fill : new Color(0xEEF0F4));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.setColor(isFocusOwner() ? Ui.BLUE : isEnabled() ? line : Ui.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
