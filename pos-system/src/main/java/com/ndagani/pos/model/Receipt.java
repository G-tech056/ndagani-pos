package com.ndagani.pos.model;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Proof of a completed payment.
 *
 * <p>This class is immutable: it is final, every field is private and final,
 * and there are no setters. Once a receipt is created it can never change.</p>
 */
public final class Receipt {

    private final PaymentMethod method;
    private final double amountDue;
    private final double amountPaid;
    private final double changeDue;
    private final String reference;
    private final LocalDateTime time;

    /**
     * @param method     how the sale was paid
     * @param amountDue  the amount the customer had to pay
     * @param amountPaid the amount the customer handed over
     * @param changeDue  the change to give back (0 for M-Pesa)
     * @param reference  the M-Pesa transaction code, or null for cash
     */
    public Receipt(PaymentMethod method, double amountDue, double amountPaid,
                   double changeDue, String reference) {
        this.method = method;
        this.amountDue = amountDue;
        this.amountPaid = amountPaid;
        this.changeDue = changeDue;
        this.reference = reference;
        this.time = LocalDateTime.now();
    }

    public PaymentMethod getMethod() { return method; }
    public double getAmountDue() { return amountDue; }
    public double getAmountPaid() { return amountPaid; }
    public double getChangeDue() { return changeDue; }
    /** @return the M-Pesa transaction code, or null for a cash payment */
    public String getReference() { return reference; }
    public LocalDateTime getTime() { return time; }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "Receipt[%s, due=%.2f, paid=%.2f, change=%.2f, ref=%s]",
                method, amountDue, amountPaid, changeDue,
                reference == null ? "-" : reference);
    }
}