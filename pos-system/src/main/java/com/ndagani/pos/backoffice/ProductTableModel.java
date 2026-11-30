package com.ndagani.pos.backoffice;

import com.ndagani.pos.model.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Supplies the product list to the back-office JTable. */
public class ProductTableModel extends AbstractTableModel {

    /** Index of the stock column, which the renderer colours red. */
    static final int STOCK_COLUMN = 4;

    private static final String[] COLUMNS =
            {"ID", "Name", "Category", "Unit price", "Stock", "Reorder level"};

    private List<Product> products = new ArrayList<>();

    /**
     * Replaces all rows and redraws the table.
     *
     * @param newProducts the products to show
     */
    public void setProducts(List<Product> newProducts) {
        products = new ArrayList<>(newProducts);
        fireTableDataChanged();
    }

    /**
     * @param modelRow a row index in the model (not the sorted view)
     * @return the product shown in that row
     */
    public Product getProductAt(int modelRow) {
        return products.get(modelRow);
    }

    @Override
    public int getRowCount() {
        return products.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 0, 4, 5 -> Integer.class;
            case 3 -> BigDecimal.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {
        Product p = products.get(row);
        return switch (column) {
            case 0 -> p.id();
            case 1 -> p.name();
            case 2 -> p.category();
            case 3 -> p.unitPrice();
            case 4 -> p.stock();
            case 5 -> p.reorderLevel();
            default -> throw new IllegalArgumentException("No column " + column);
        };
    }
}