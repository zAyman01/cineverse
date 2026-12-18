package com.cineverse.model;

import com.cineverse.util.Validate;

import java.time.Instant;
import java.util.Objects;

/**
 * Proof of a completed payment.
 *
 * @param transactionId   unique transaction identifier
 * @param method          payment method name
 * @param amount          amount paid in EGP, must be positive
 * @param maskedReference card, wallet or gift card reference with only the last digits visible
 * @param timestamp       time the payment completed
 * @param status          payment status
 */
public record PaymentReceipt(
        String transactionId,
        String method,
        double amount,
        String maskedReference,
        Instant timestamp,
        String status) {

    /**
     * Validates the receipt.
     *
     * @throws IllegalArgumentException if a text is blank or the amount is not positive
     * @throws NullPointerException     if the timestamp is {@code null}
     */
    public PaymentReceipt {
        Validate.requireText(transactionId, "Transaction ID");
        Validate.requireText(method, "Payment method");
        Validate.requireText(maskedReference, "Masked reference");
        Validate.requireText(status, "Payment status");
        Objects.requireNonNull(timestamp, "Timestamp is required");
        if (Validate.requireNonNegative(amount, "Amount") == 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
