
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;

/**
 * Defines interchangeable payment methods for CineVerse checkout.
 */
// [Pattern: Strategy - Strategy Interface]
public interface PaymentStrategy {

    /**
     * Returns the display name of this payment method.
     *
     * @return payment method name
     */
    String getMethodName();

    /**
     * Executes a payment.
     *
     * @param amount payment amount, rounded to two decimal places before charging
     * @param customerName name of the paying customer
     * @return receipt for the completed payment
     * @throws IllegalArgumentException if the payment details are invalid
     */
    PaymentReceipt pay(double amount, String customerName);
}
