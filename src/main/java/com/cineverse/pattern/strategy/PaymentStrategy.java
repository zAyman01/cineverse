package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;

/**
 * A way to pay. The customer chooses a method at checkout, and the booking code treats them all
 * the same.
 */
// [Pattern: Strategy - Strategy Interface] Implemented by every payment method.
public interface PaymentStrategy {

    /**
     * Returns the name shown to the user.
     *
     * @return payment method name
     */
    String getMethodName();

    /**
     * Charges the customer.
     *
     * @param amount       amount in EGP, rounded to two decimal places before charging
     * @param customerName name of the paying customer
     * @return receipt for the completed payment
     * @throws IllegalArgumentException if the amount or name is invalid, or the payment is refused
     */
    PaymentReceipt pay(double amount, String customerName);
}
