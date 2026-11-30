package com.ndagani.pos.backoffice;

import com.ndagani.pos.dao.JdbcProductDao;
import com.ndagani.pos.dao.JdbcSaleDao;
import com.ndagani.pos.dao.ProductDao;
import com.ndagani.pos.dao.SaleDao;
import com.ndagani.pos.model.Product;
import com.ndagani.pos.model.ProductSales;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingWorker;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * The daily sales report. The administrator picks a date and the report
 * shows, for every product, the quantity sold and the amount earned.
 *
 * <p>The report is loaded by a {@link SwingWorker} so the window never
 * freezes: the worker runs the queries in the background, publish() sends
 * its progress, process() moves the JProgressBar on the Event Dispatch
 * Thread, and done() fills the table.</p>
 */
public class DailySalesReportDialog extends JDialog {

    private final ProductDao productDao = new JdbcProductDao();
    private final SaleDao saleDao = new JdbcSaleDao();
    private final ReportTableModel tableModel = new ReportTableModel();
    private final JSpinner dateSpinner =
            new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
    private final JButton loadButton = new JButton("Load report");
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel totalLabel = new JLabel(" ");

    /**
     * @param owner the back-office window that opens this dialog
     */
    public DailySalesReportDialog(JFrame owner) {
        super(owner, "Daily Sales Report", false);
        setLayout(new BorderLayout(10, 10));

        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        loadButton.addActionListener(e -> loadReport());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Date:"));
        top.add(dateSpinner);
        top.add(loadButton);

        JTable table = new JTable(tableModel);
        table.setDefaultRenderer(BigDecimal.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof BigDecimal amount
                        ? String.format(Locale.ROOT, "KES %,.2f", amount) : "");
                setHorizontalAlignment(RIGHT);
            }
        });

        progressBar.setStringPainted(true);
        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(totalLabel, BorderLayout.NORTH);
        bottom.add(progressBar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setSize(620, 520);
        setLocationRelativeTo(owner);
    }

    /** Loads the report for the selected date in a background SwingWorker. */
    private void loadReport() {
        LocalDate date = ((Date) dateSpinner.getValue())
                .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        loadButton.setEnabled(false);
        tableModel.setRows(new ArrayList<>());
        totalLabel.setText("Loading the report for " + date + "...");
        progressBar.setValue(0);

        // The worker returns the rows when it finishes and publishes progress percentages.
        new SwingWorker<List<ProductSales>, Integer>() {
            @Override
            protected List<ProductSales> doInBackground() throws Exception {
                List<Product> products = productDao.findAll();
                List<ProductSales> rows = new ArrayList<>();
                for (int i = 0; i < products.size(); i++) {
                    rows.add(saleDao.productSalesOn(products.get(i), date));
                    publish((i + 1) * 100 / products.size());
                    // A short pause so the progress bar is visible on a fast
                    // laptop. It can be removed without changing the result.
                    Thread.sleep(100);
                }
                return rows;
            }

            @Override
            protected void process(List<Integer> percentages) {
                // Runs on the Event Dispatch Thread. Several values may arrive at
                // once, and only the latest matters.
                progressBar.setValue(percentages.get(percentages.size() - 1));
            }

            @Override
            protected void done() {
                loadButton.setEnabled(true);
                try {
                    List<ProductSales> rows = get();
                    tableModel.setRows(rows);
                    int quantity = rows.stream().mapToInt(ProductSales::quantitySold).sum();
                    BigDecimal amount = rows.stream().map(ProductSales::amountEarned)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    totalLabel.setText(String.format(Locale.ROOT,
                            "%s: %d items sold, KES %,.2f earned", date, quantity, amount));
                } catch (InterruptedException | ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    totalLabel.setText(" ");
                    JOptionPane.showMessageDialog(DailySalesReportDialog.this,
                            "Could not load the report: " + cause.getMessage(),
                            "Daily Sales Report", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /** Supplies the report rows to the JTable. */
    private static class ReportTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Product", "Quantity sold", "Amount earned"};
        private List<ProductSales> rows = new ArrayList<>();

        void setRows(List<ProductSales> newRows) {
            rows = new ArrayList<>(newRows);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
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
                case 1 -> Integer.class;
                case 2 -> BigDecimal.class;
                default -> String.class;
            };
        }

        @Override
        public Object getValueAt(int row, int column) {
            ProductSales r = rows.get(row);
            return switch (column) {
                case 0 -> r.productName();
                case 1 -> r.quantitySold();
                case 2 -> r.amountEarned();
                default -> throw new IllegalArgumentException("No column " + column);
            };
        }
    }
}