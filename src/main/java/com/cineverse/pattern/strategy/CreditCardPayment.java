
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.util.PatternTraceLogger;

import java.time.Instant;
import java.util.UUID;

/**
 * Processes payments using a credit card.
 */
// [Pattern: Strategy - ConcreteStrategy]
public class CreditCardPayment implements PaymentStrategy {

    private final String maskedReference;


    public CreditCardPayment(String cardNumber) {
        if (cardNumber == null || !cardNumber.matches("\\d{12,19}")) {
            throw new IllegalArgumentException(
                    "Card number must contain 12 to 19 digits."
            );
        }

        this.maskedReference =
                "****" + cardNumber.substring(cardNumber.length() - 4);
    }


    @Override
    public String getMethodName() {
        return "Credit Card";
    }


    @Override
    public PaymentReceipt pay(double amount, String customerName) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive and finite."
            );
        }

        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }

        PaymentReceipt receipt = new PaymentReceipt(
                UUID.randomUUID().toString(),
                getMethodName(),
                amount,
                maskedReference,
                Instant.now(),
                "SUCCESS"
        );

        PatternTraceLogger.getInstance().record(
                "Strategy",
                "CreditCardPayment",
                "Credit card payment completed for " + customerName
                        + ", amount=" + amount
                        + ", reference=" + maskedReference
        );

        return receipt;
    }
}
