package ma.repairflow.repair.view;

import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** Zone centrale d'un écran : suit la largeur de la fenêtre et défile en hauteur. */
public class Page extends JPanel implements Scrollable {

    private final String breadcrumb;

    public Page(String breadcrumb, java.awt.Component... blocks) {
        super(new java.awt.BorderLayout());
        this.breadcrumb = breadcrumb;
        setBackground(Ui.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));
        add(Ui.column(20, blocks), java.awt.BorderLayout.NORTH);
    }

    public String breadcrumb() {
        return breadcrumb;
    }

    /** Titre et sous-titre en haut de chaque écran. */
    public static JPanel title(String title, String subtitle) {
        return Ui.column(6, Ui.label(title, java.awt.Font.BOLD, 30, Ui.TEXT),
                Ui.label(subtitle, java.awt.Font.PLAIN, 14, Ui.MUTED));
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return visible.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return getParent().getWidth() >= 900;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent().getHeight() > getPreferredSize().height;
    }
}
