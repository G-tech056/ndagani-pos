package com.ndagani.pos.rmi;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** The head-office service itself. It runs inside the server program. */
public class HeadOfficeServiceImpl extends UnicastRemoteObject implements HeadOfficeService {

    // The price changes that head office has decided (product ids from schema.sql).
    private final List<PriceUpdate> updates = List.of(
            new PriceUpdate(1, new BigDecimal("480.00")),     // Maize Seed H614
            new PriceUpdate(5, new BigDecimal("6000.00")),    // DAP Fertiliser
            new PriceUpdate(10, new BigDecimal("3300.00")));  // Layers Mash

    /**
     * @throws RemoteException if the object cannot be exported for RMI
     */
    public HeadOfficeServiceImpl() throws RemoteException {
        super();
    }
    
     /** {@inheritDoc} */
    @Override
    public List<PriceUpdate> getPriceUpdates() throws RemoteException {
        System.out.println("A shop asked for price updates: sending " + updates.size());
        return updates;
    }
    
     /** {@inheritDoc} */
    @Override
    public void submitDailyTotal(String branchCode, LocalDate date, double total)
            throws RemoteException {
        System.out.println(String.format(Locale.ROOT,
                "Daily total received from %s for %s: KES %,.2f", branchCode, date, total));
    }
}

