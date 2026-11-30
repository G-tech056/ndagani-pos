package com.ndagani.pos.model;

/** Payment by M-Pesa. It accepts only a 10-character transaction code. */
public class MpesaPayment extends Payment {

    private final String transactionCode;

    /**
     * @param transactionCode the M-Pesa code, exactly 10 letters or digits
     * @throws IllegalArgumentException if the code is not 10 letters or digits
     */
    public MpesaPayment(String transactionCode) {
        if (transactionCode == null || !transactionCode.matches("[A-Za-z0-9]{10}")) {
            throw new IllegalArgumentException(
                    "An M-Pesa transaction code has exactly 10 letters or digits.");
        }
        this.transactionCode = transactionCode.toUpperCase();
    }

    @Override
    public Receipt process(double amount) {
        return new Receipt(PaymentMethod.MPESA, amount, amount, 0.0, transactionCode);
    }
}