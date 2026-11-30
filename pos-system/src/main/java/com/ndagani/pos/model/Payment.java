package com.ndagani.pos.model;

/** A way of paying for a sale. Each subclass decides how a payment is processed. */
public abstract class Payment {

    /**
     * Processes a payment of the given amount.
     *
     * @param amount the amount due, in KES
     * @return the receipt for the payment
     * @throws IllegalArgumentException if the payment cannot be accepted
     */
    public abstract Receipt process(double amount);
}