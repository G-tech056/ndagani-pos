package com.ndagani.pos.backoffice;

import com.ndagani.pos.model.Product;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.Locale;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Custom TableCellRenderer for the product table. It shows prices in the
 * form KES 1,250.00 and shows the stock in red when it is at or below the
 * product's reorder level.
 */
public class ProductCellRenderer extends DefaultTableCellRenderer {

        @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        // The renderer remembers any colour set with setForeground(), and one
        // object draws every cell, so forget the old colour first.
        setForeground(null);
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // The renderer object is reused for every cell, so reset what we change.
        setFont(table.getFont());
        setHorizontalAlignment(value instanceof Number ? RIGHT : LEFT);

        if (value instanceof BigDecimal price) {
            setText(String.format(Locale.ROOT, "KES %,.2f", price));
        }

        if (table.convertColumnIndexToModel(column) == ProductTableModel.STOCK_COLUMN) {
            int modelRow = table.convertRowIndexToModel(row);
            Product product = ((ProductTableModel) table.getModel()).getProductAt(modelRow);
            if (product.isLowStock()) {
                setForeground(Color.RED);
                setFont(getFont().deriveFont(Font.BOLD));
            }
        }
        return this;
    }
}