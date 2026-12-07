package com.ndagani.pos.dao;

import com.ndagani.pos.model.Product;
import com.ndagani.pos.model.ProductSales;
import com.ndagani.pos.model.Sale;
import java.sql.SQLException;
import java.time.LocalDate;
import java.math.BigDecimal;

/** Data access for the sales and sale_items tables. */
public interface SaleDao {

    /**
     * Saves a sale in one transaction: inserts the sales row, inserts every
     * sale_items row and reduces the stock of each product. The transaction
     * commits only if every step succeeds. If any product has less stock than
     * the quantity sold, everything is rolled back and nothing is saved.
     *
     * @param sale the sale to save (its id is ignored)
     * @return the id generated for the new sale
     * @throws InsufficientStockException if a product has too little stock
     * @throws SQLException               if the database fails
     */
    int saveSale(Sale sale) throws SQLException, InsufficientStockException;

    /**
     * Totals what one product sold on one day.
     *
     * @param product the product to report on
     * @param date    the day to report on
     * @return the quantity sold and the amount earned (both zero if nothing sold)
     * @throws SQLException if the database cannot be read
     */
    ProductSales productSalesOn(Product product, LocalDate date) throws SQLException;
    
      /**
     * Totals every sale made on one day.
     *
     * @param date the day to total
     * @return the sum of the sales totals (zero if there were none)
     * @throws SQLException if the database cannot be read
     */
    BigDecimal totalOn(LocalDate date) throws SQLException;
}