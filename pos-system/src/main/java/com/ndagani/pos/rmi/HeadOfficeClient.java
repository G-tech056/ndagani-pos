package com.ndagani.pos.rmi;

import com.ndagani.pos.dao.JdbcProductDao;
import com.ndagani.pos.dao.JdbcSaleDao;
import com.ndagani.pos.dao.ProductDao;
import com.ndagani.pos.dao.SaleDao;
import java.math.BigDecimal;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** The shop's side of the synchronisation with head office. */
public class HeadOfficeClient {

    private static final String HOST = "localhost";
    private static final String BRANCH_CODE = "NDAGANI-01";

    private final ProductDao productDao = new JdbcProductDao();
    private final SaleDao saleDao = new JdbcSaleDao();

    /**
     * Fetches the price updates, applies them through the product DAO, and
     * sends today's sales total to head office.
     *
     * @return a message describing what was done
     * @throws HeadOfficeOfflineException if the server cannot be reached
     * @throws SQLException               if the shop's database fails
     */
    public String synchronise() throws HeadOfficeOfflineException, SQLException {
        HeadOfficeService service = connect();
        try {
            List<PriceUpdate> updates = service.getPriceUpdates();
            for (PriceUpdate update : updates) {
                productDao.updatePrice(update.getProductId(), update.getNewPrice());
            }
            LocalDate today = LocalDate.now();
            BigDecimal total = saleDao.totalOn(today);
            service.submitDailyTotal(BRANCH_CODE, today, total.doubleValue());
            return String.format(Locale.ROOT,
                    "Synchronised: %d price updates applied, today's total KES %,.2f sent.",
                    updates.size(), total);
        } catch (RemoteException e) {
            throw new HeadOfficeOfflineException(e);
        }
    }

    private HeadOfficeService connect() throws HeadOfficeOfflineException {
        try {
            Registry registry = LocateRegistry.getRegistry(HOST, HeadOfficeService.PORT);
            return (HeadOfficeService) registry.lookup(HeadOfficeService.NAME);
        } catch (RemoteException | NotBoundException e) {
            throw new HeadOfficeOfflineException(e);
        }
    }
}