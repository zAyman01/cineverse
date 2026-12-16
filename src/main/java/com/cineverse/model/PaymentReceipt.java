
package com.cineverse.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable record containing the details of a completed payment.
 */
public final class PaymentReceipt {

    private final String transactionId;
    private final String method;
    private final double amount;
    private final String maskedReference;
    private final Instant timestamp;
    private final String status;

    /**
     * Creates a payment receipt.
     *
     * @param transactionId unique transaction identifier
     * @param method payment method name
     * @param amount amount paid, positive and finite
     * @param maskedReference masked card, wallet, or gift card reference
     * @param timestamp time the payment completed
     * @param status payment status
     * @throws IllegalArgumentException if a text field is blank or the amount is invalid
     * @throws NullPointerException if the timestamp is null
     */
    public PaymentReceipt(
            String transactionId,
            String method,
            double amount,
            String maskedReference,
            Instant timestamp,
            String status
    ) {
        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException("Transaction ID is required.");
        }
        if (method == null || method.isBlank()) {
            throw new IllegalArgumentException("Payment method is required.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive and finite.");
        }
        if (maskedReference == null || maskedReference.isBlank()) {
            throw new IllegalArgumentException("Masked reference is required.");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Payment status is required.");
        }

        this.transactionId = transactionId;
        this.method = method;
        this.amount = amount;
        this.maskedReference = maskedReference;
        this.timestamp = Objects.requireNonNull(
                timestamp,
                "Timestamp cannot be null."
        );
        this.status = status;
    }

    /**
     * Returns the unique transaction identifier.
     *
     * @return transaction identifier
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Returns the payment method name.
     *
     * @return payment method name
     */
    public String getMethod() {
        return method;
    }

    /**
     * Returns the amount paid.
     *
     * @return amount paid
     */
    public double getAmount() {
        return amount;
    }

    /**
     * Returns the masked payment reference.
     *
     * @return masked reference
     */
    public String getMaskedReference() {
        return maskedReference;
    }

    /**
     * Returns the time the payment completed.
     *
     * @return payment timestamp
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the payment status.
     *
     * @return payment status
     */
    public String getStatus() {
        return status;
    }
}
