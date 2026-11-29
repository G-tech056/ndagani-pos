package com.ndagani.pos.dao;

import com.ndagani.pos.model.Sale;
import java.sql.SQLException;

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
}