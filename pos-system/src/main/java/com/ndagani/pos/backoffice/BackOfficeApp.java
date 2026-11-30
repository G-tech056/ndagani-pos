package com.ndagani.pos.backoffice;

import javax.swing.SwingUtilities;

/** Start-up class of the Swing back-office application. */
public class BackOfficeApp {

    /**
     * Starts the back office on its own.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        open();
    }

    /**
     * Creates and shows the back-office window. Swing windows must be created
     * on the Event Dispatch Thread, so the work is handed to invokeLater().
     * The JavaFX client calls this method when the administrator chooses
     * Open Back Office.
     */
    public static void open() {
        SwingUtilities.invokeLater(() -> new BackOfficeFrame().setVisible(true));
    }
}