package ma.repairflow.repair.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.LongConsumer;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import ma.repairflow.repair.model.RepairOrder;
import ma.repairflow.repair.model.RepairStatus;

/** Tableau des dossiers (tableau de bord et liste). */
public final class RepairTable {

    private static final String[] COLUMNS = { "Dossier ↓", "Client", "Appareils", "État général",
            "Date de création", "Montant total", "" };

    private RepairTable() {
    }

    public static JPanel create(List<RepairOrder> orders, LongConsumer open) {
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (RepairOrder order : orders) {
            int count = order.getItems().size();
            model.addRow(new Object[] { order.getReference(), order.getClientName(),
                    count + (count > 1 ? " appareils" : " appareil"), order.getStatus(),
                    order.getCreatedAt().format(Ui.SHORT_DATE), Ui.money(order.getTotal()), "Ouvrir ›" });
        }

        JTable table = new JTable(model);
        table.setRowHeight(47);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Ui.BORDER);
        table.setSelectionBackground(Ui.SOFT_BLUE);
        table.setSelectionForeground(Ui.TEXT);
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                JLabel label = Ui.label(String.valueOf(value), Font.BOLD, 12, Ui.MUTED);
                label.setOpaque(true);
                label.setBackground(Ui.BACKGROUND);
                label.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
                return label;
            }
        });
        table.setDefaultRenderer(Object.class, new CellRenderer());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                if (row >= 0) {
                    open.accept(orders.get(row).getId());
                }
            }
        });
        table.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "open");
        table.getActionMap().put("open", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                if (table.getSelectedRow() >= 0) {
                    open.accept(orders.get(table.getSelectedRow()).getId());
                }
            }
        });

        JPanel content = Ui.column(0, table.getTableHeader(), table);
        return new Ui.Card(Color.WHITE, Ui.BORDER, 1, content);
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focus, int row, int column) {
            Color background = selected ? Ui.SOFT_BLUE : Color.WHITE;
            if (value instanceof RepairStatus status) {
                JPanel cell = new JPanel(new GridBagLayout());
                cell.setBackground(background);
                java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
                c.weightx = 1;
                c.anchor = java.awt.GridBagConstraints.WEST;
                c.insets = new java.awt.Insets(0, 20, 0, 0);
                cell.add(new Ui.Badge(status), c);
                return cell;
            }
            boolean link = column == 0 || column == 6;
            JLabel label = Ui.label(String.valueOf(value), link ? Font.BOLD : Font.PLAIN, 13,
                    link ? Ui.BLUE : column == 2 || column == 4 ? Ui.MUTED : Ui.TEXT);
            label.setOpaque(true);
            label.setBackground(background);
            label.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
            return label;
        }
    }
}
