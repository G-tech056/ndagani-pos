package com.ndagani.pos.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

/** The remote interface of the head-office service, reached through RMI. */
public interface HeadOfficeService extends Remote {

    /** The port of the RMI registry. */
    int PORT = 1099;

    /** The name under which the service is registered. */
    String NAME = "HeadOfficeService";

    /**
     * Returns the price changes decided at head office.
     *
     * @return the price updates to apply in the shop
     * @throws RemoteException if the call fails
     */
    List<PriceUpdate> getPriceUpdates() throws RemoteException;

    /**
     * Sends the shop's daily sales total to head office.
     *
     * @param branchCode the code of the shop
     * @param date       the day the total is for
     * @param total      the total sales of that day, in KES
     * @throws RemoteException if the call fails
     */
    void submitDailyTotal(String branchCode, LocalDate date, double total) throws RemoteException;
}