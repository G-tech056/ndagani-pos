package com.ndagani.pos.model;

import java.util.Locale;

/** Payment in cash. It computes the change due. */
public class CashPayment extends Payment {

    private final double amountTendered;

    /**
     * @param amountTendered the cash handed over by the customer
     * @throws IllegalArgumentException if the amount is not positive
     */
    public CashPayment(double amountTendered) {
        if (amountTendered <= 0) {
            throw new IllegalArgumentException("Enter the cash received.");
        }
        this.amountTendered = amountTendered;
    }

    @Override
    public Receipt process(double amount) {
        if (amountTendered < amount) {
            throw new IllegalArgumentException(String.format(Locale.ROOT,
                    "Cash received (KES %.2f) is less than the amount due (KES %.2f).",
                    amountTendered, amount));
        }
        double change = Math.round((amountTendered - amount) * 100.0) / 100.0;
        return new Receipt(PaymentMethod.CASH, amount, amountTendered, change, null);
    }
}