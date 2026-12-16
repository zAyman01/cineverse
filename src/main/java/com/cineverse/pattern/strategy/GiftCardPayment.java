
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
     * @param initialBalance available gift card balance, rounded to two decimal places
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
        this.balance = PaymentValidation.roundToCents(initialBalance);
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

    /**
     * Charges the gift card and deducts the amount from its balance.
     *
     * @param amount payment amount, rounded to two decimal places before charging
     * @param customerName name of the paying customer
     * @return receipt for the completed payment
     * @throws IllegalArgumentException if the amount or customer name is invalid,
     *         or the balance is insufficient
     */
    @Override
    public synchronized PaymentReceipt pay(
            double amount,
            String customerName
    ) {
        double chargedAmount = PaymentValidation.requireAmount(amount);
        PaymentValidation.requireCustomerName(customerName);

        if (chargedAmount > balance) {
            throw new IllegalArgumentException(
                    "Insufficient gift card balance."
            );
        }

        balance = PaymentValidation.roundToCents(balance - chargedAmount);

        PaymentReceipt receipt = new PaymentReceipt(
                UUID.randomUUID().toString(),
                getMethodName(),
                chargedAmount,
                maskedReference,
                Instant.now(),
                "SUCCESS"
        );

        PatternTraceLogger.getInstance().record(
                "Strategy",
                "GiftCardPayment",
                "Gift card payment completed for " + customerName
                        + ", amount=" + chargedAmount
                        + ", remainingBalance=" + balance
                        + ", reference=" + maskedReference
        );

        return receipt;
    }

    /**
     * Returns the remaining gift card balance.
     *
     * @return remaining balance
     */
    public synchronized double getBalance() {
        return balance;
    }
}
