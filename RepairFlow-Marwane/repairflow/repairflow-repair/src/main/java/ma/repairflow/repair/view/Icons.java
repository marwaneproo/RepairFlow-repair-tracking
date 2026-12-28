package ma.repairflow.repair.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.Icon;

/** Icônes dessinées en Java (aucune image à charger). */
public final class Icons {

    public enum Shape {
        DIAMOND, DOT, LIST, ARROWS, RING, USER, SEARCH, CHEVRON, LOGO
    }

    private Icons() {
    }

    public static Icon of(Shape shape, Color color) {
        int size = shape == Shape.LOGO ? 36 : 16;
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = Ui.smooth(g);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                draw(g2, shape);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private static void draw(Graphics2D g, Shape shape) {
        switch (shape) {
            case DIAMOND -> g.drawPolygon(new int[] { 8, 15, 8, 1 }, new int[] { 1, 8, 15, 8 }, 4);
            case DOT -> {
                g.drawOval(2, 2, 12, 12);
                g.fillOval(5, 5, 7, 7);
            }
            case LIST -> {
                g.drawRect(2, 2, 12, 12);
                g.drawLine(4, 6, 12, 6);
                g.drawLine(4, 10, 12, 10);
            }
            case ARROWS -> {
                g.drawLine(1, 5, 14, 5);
                g.drawLine(11, 2, 14, 5);
                g.drawLine(2, 11, 15, 11);
                g.drawLine(2, 11, 5, 14);
            }
            case RING -> g.drawOval(2, 2, 11, 11);
            case USER -> {
                g.drawOval(5, 1, 6, 6);
                g.drawArc(2, 9, 12, 11, 0, 180);
            }
            case SEARCH -> {
                g.drawOval(2, 2, 9, 9);
                g.drawLine(10, 10, 14, 14);
            }
            case CHEVRON -> {
                g.drawLine(4, 6, 8, 10);
                g.drawLine(8, 10, 12, 6);
            }
            case LOGO -> {
                g.setColor(Ui.BLUE);
                g.fillRoundRect(0, 0, 36, 36, 12, 12);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(11, 25, 19, 17);
                g.setStroke(new BasicStroke(2f));
                g.drawArc(17, 9, 11, 11, 90, 270);
                g.drawLine(10, 9, 10, 15);
                g.drawLine(7, 12, 13, 12);
            }
        }
    }
}
