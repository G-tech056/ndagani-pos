package com.ndagani.pos.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/** Start-up class of the head-office server. It registers the service on port 1099. */
public class HeadOfficeServer {

    /**
     * @param args not used
     * @throws Exception if the registry or the service cannot be started
     */
    public static void main(String[] args) throws Exception {
        // Everything runs on this computer, so tell RMI to use "localhost".
        System.setProperty("java.rmi.server.hostname", "localhost");
        Registry registry = LocateRegistry.createRegistry(HeadOfficeService.PORT);
        registry.rebind(HeadOfficeService.NAME, new HeadOfficeServiceImpl());
        System.out.println("Head office service ready on port " + HeadOfficeService.PORT
                + ". Press Ctrl+C to stop.");
    }
}