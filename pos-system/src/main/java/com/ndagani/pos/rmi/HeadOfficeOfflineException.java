package com.ndagani.pos.rmi;

/** Thrown when the head-office server cannot be reached. */
public class HeadOfficeOfflineException extends Exception {

    /** @param cause the network or RMI error behind the failure */
    public HeadOfficeOfflineException(Throwable cause) {
        super("Head office offline", cause);
    }
}