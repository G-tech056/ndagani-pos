package com.ndagani.pos.backoffice;

import com.ndagani.pos.dao.JdbcProductDao;
import com.ndagani.pos.dao.ProductDao;
import com.ndagani.pos.model.Product;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;

/**
 * The back-office window: a menu bar, the product table in the centre and
 * a product form on the east side (GridBagLayout inside a BorderLayout).
 */
public class BackOfficeFrame extends JFrame {

    private final ProductDao productDao = new JdbcProductDao();
    private final ProductTableModel tableModel = new ProductTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField nameField = new JTextField(18);
    private final JTextField categoryField = new JTextField(18);
    private final JTextField priceField = new JTextField(18);
    private final JTextField stockField = new JTextField(18);
    private final JTextField reorderField = new JTextField(18);
    private final JLabel statusLabel = new JLabel(" ");

    /** Builds the window. Call it on the Event Dispatch Thread. */
    public BackOfficeFrame() {
        super("Ndagani Agrovet - Back Office");
        // DISPOSE, not EXIT, so closing this window never stops the JavaFX client.
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setJMenuBar(buildMenuBar());

        setLayout(new BorderLayout(10, 10));
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);
        add(statusLabel, BorderLayout.SOUTH);

        configureTable();
        setSize(1050, 520);
        setLocationRelativeTo(null);
        refresh();
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        JMenuItem refreshItem = new JMenuItem("Refresh");
        refreshItem.addActionListener(e -> refresh());
        JMenuItem exitItem = new JMenuItem("Close");
        exitItem.addActionListener(e -> dispose());
        file.add(refreshItem);
        file.add(exitItem);

        JMenu reports = new JMenu("Reports");
        JMenuItem dailySales = new JMenuItem("Daily Sales Report...");
        dailySales.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "The daily sales report is built in the next step."));
        reports.add(dailySales);

        bar.add(file);
        bar.add(reports);
        return bar;
    }

    private void configureTable() {
        ProductCellRenderer renderer = new ProductCellRenderer();
        for (Class<?> type : new Class<?>[]{Object.class, String.class,
                Integer.class, BigDecimal.class}) {
            table.setDefaultRenderer(type, renderer);
        }
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });
    }

    private JPanel buildForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Product details"));

        String[] labels = {"Name:", "Category:", "Unit price (KES):", "Stock:", "Reorder level:"};
        JTextField[] fields = {nameField, categoryField, priceField, stockField, reorderField};

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0;
            c.gridy = i;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            panel.add(new JLabel(labels[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add(fields[i], c);
        }

        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addProduct());
        JButton updateButton = new JButton("Update");
        updateButton.addActionListener(e -> updateProduct());
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteProduct());
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearForm());
        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        c.gridx = 0;
        c.gridy = labels.length;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(15, 5, 5, 5);
        panel.add(buttons, c);

        // An empty filler row that takes the spare height, so the form stays at the top.
        c.gridy = labels.length + 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        panel.add(new JPanel(), c);
        return panel;
    }

    /** Loads the products in a SwingWorker so the window never freezes. */
    private void refresh() {
        statusLabel.setText("Loading products...");
        new SwingWorker<List<Product>, Void>() {
            @Override
            protected List<Product> doInBackground() throws Exception {
                return productDao.findAll();
            }

            @Override
            protected void done() {
                try {
                    tableModel.setProducts(get());
                    statusLabel.setText(tableModel.getRowCount() + " products.");
                } catch (InterruptedException | ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    showError("Could not load the products: " + cause.getMessage());
                }
            }
        }.execute();
    }

    private void addProduct() {
        Product product = readForm(0);
        if (product == null) {
            return;
        }
        try {
            productDao.insert(product);
            clearForm();
            refresh();
            statusLabel.setText("Product added.");
        } catch (SQLException e) {
            showError("Could not add the product: " + e.getMessage());
        }
    }

    private void updateProduct() {
        Product selected = selectedProduct();
        if (selected == null) {
            showError("Select a product in the table first.");
            return;
        }
        Product product = readForm(selected.id());
        if (product == null) {
            return;
        }
        try {
            productDao.update(product);
            refresh();
            statusLabel.setText("Product updated.");
        } catch (SQLException e) {
            showError("Could not update the product: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        Product selected = selectedProduct();
        if (selected == null) {
            showError("Select a product in the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + selected.name() + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            productDao.delete(selected.id());
            clearForm();
            refresh();
            statusLabel.setText("Product deleted.");
        } catch (SQLIntegrityConstraintViolationException e) {
            showError(selected.name() + " has already been sold, so it cannot be deleted.");
        } catch (SQLException e) {
            showError("Could not delete the product: " + e.getMessage());
        }
    }

    /** @return the selected product, or null if no row is selected */
    private Product selectedProduct() {
        int row = table.getSelectedRow();
        return row < 0 ? null : tableModel.getProductAt(table.convertRowIndexToModel(row));
    }

    private void fillForm() {
        Product p = selectedProduct();
        if (p == null) {
            return;
        }
        nameField.setText(p.name());
        categoryField.setText(p.category());
        priceField.setText(p.unitPrice().toPlainString());
        stockField.setText(String.valueOf(p.stock()));
        reorderField.setText(String.valueOf(p.reorderLevel()));
    }

    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        stockField.setText("");
        reorderField.setText("");
    }

    /**
     * Reads and checks the form.
     *
     * @param id the product id to put in the result (0 for a new product)
     * @return the product, or null if something is invalid (a message has been shown)
     */
    private Product readForm(int id) {
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        if (name.isEmpty() || name.length() > 80) {
            showError("The name is required (up to 80 characters).");
            return null;
        }
        if (category.isEmpty() || category.length() > 40) {
            showError("The category is required (up to 40 characters).");
            return null;
        }
        try {
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            int reorder = Integer.parseInt(reorderField.getText().trim());
            if (price.signum() < 0 || stock < 0 || reorder < 0) {
                showError("The price, stock and reorder level cannot be negative.");
                return null;
            }
            return new Product(id, name, category,
                    price.setScale(2, RoundingMode.HALF_UP), stock, reorder);
        } catch (NumberFormatException e) {
            showError("The price must be a number, and the stock and reorder level must be whole numbers.");
            return null;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Back Office", JOptionPane.ERROR_MESSAGE);
    }
}