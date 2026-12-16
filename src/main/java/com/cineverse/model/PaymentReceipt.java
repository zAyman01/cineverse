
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

    public String getTransactionId() {
        return transactionId;
    }

    public String getMethod() {
        return method;
    }

    public double getAmount() {
        return amount;
    }

    public String getMaskedReference() {
        return maskedReference;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getStatus() {
        return status;
    }
}
