
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.util.PatternTraceLogger;

import java.time.Instant;
import java.util.UUID;

/**
 * Processes payments using a gift card with a stored balance.
 */
// [Pattern: Strategy - ConcreteStrategy]
public class GiftCardPayment implements PaymentStrategy {

    private final String maskedReference;
    private double balance;

    /**
     * Creates a gift card payment strategy.
     *
     * @param giftCardCode gift card code containing 8 to 20 letters or digits
     * @param initialBalance available gift card balance
     * @throws IllegalArgumentException if the code or balance is invalid
     */
    public GiftCardPayment(String giftCardCode, double initialBalance) {
        if (giftCardCode == null
                || !giftCardCode.matches("[A-Za-z0-9]{8,20}")) {
            throw new IllegalArgumentException(
                    "Gift card code must contain 8 to 20 letters or digits."
            );
        }

        if (!Double.isFinite(initialBalance) || initialBalance < 0) {
            throw new IllegalArgumentException(
                    "Gift card balance must be finite and non-negative."
            );
        }

        this.maskedReference =
                "****" + giftCardCode.substring(giftCardCode.length() - 4);
        this.balance = initialBalance;
    }

    /**
     * Returns the payment method name.
     *
     * @return Gift Card
     */
    @Override
    public String getMethodName() {
        return "Gift Card";
    }


    @Override
    public synchronized PaymentReceipt pay(
            double amount,
            String customerName
    ) {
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

        if (amount > balance) {
            throw new IllegalArgumentException(
                    "Insufficient gift card balance."
            );
        }

        balance = Math.round((balance - amount) * 100.0) / 100.0;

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
                "GiftCardPayment",
                "Gift card payment completed for " + customerName
                        + ", amount=" + amount
                        + ", remainingBalance=" + balance
                        + ", reference=" + maskedReference
        );

        return receipt;
    }

  
    public synchronized double getBalance() {
        return balance;
    }
}
