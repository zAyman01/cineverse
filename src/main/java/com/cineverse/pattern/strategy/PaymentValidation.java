package com.cineverse.pattern.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Input checks shared by every {@link PaymentStrategy} implementation.
 */
final class PaymentValidation {

    private PaymentValidation() {
    }

    /**
     * Validates a payment amount and rounds it to whole cents.
     *
     * @param amount requested payment amount
     * @return the amount rounded half-up to two decimal places
     * @throws IllegalArgumentException if the amount is not finite or is below one cent after rounding
     */
    static double requireAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive and finite."
            );
        }

        double rounded = roundToCents(amount);
        if (rounded <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be at least 0.01."
            );
        }
        return rounded;
    }

    /**
     * Validates that a customer name is present.
     *
     * @param customerName name of the paying customer
     * @throws IllegalArgumentException if the name is null or blank
     */
    static void requireCustomerName(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }
    }

    /**
     * Rounds a finite monetary value half-up to two decimal places.
     *
     * @param value finite monetary value
     * @return the rounded value
     */
    static double roundToCents(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
