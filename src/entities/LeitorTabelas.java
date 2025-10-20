package entities;

import java.awt.Color;
import java.awt.Component;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class LeitorTabelas extends DefaultTableCellRenderer {

    private final List<Caminhoes> listaDeDados;

    public LeitorTabelas(List<Caminhoes> listaDeDados) {
        this.listaDeDados = listaDeDados;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        int modelRow = table.convertRowIndexToModel(row);
        Caminhoes caminhao = listaDeDados.get(modelRow);

        if (!caminhao.isAtivo()) {
            c.setBackground(new Color(235, 235, 235));
            c.setForeground(Color.GRAY);
        } else {
            c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
        }
        return c;
    }
}
