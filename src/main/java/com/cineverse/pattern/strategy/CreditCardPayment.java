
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

    /**
     * Creates a credit card payment strategy.
     *
     * @param cardNumber card number containing 12 to 19 digits
     * @throws IllegalArgumentException if the card number is invalid
     */
    public CreditCardPayment(String cardNumber) {
        if (cardNumber == null || !cardNumber.matches("\\d{12,19}")) {
            throw new IllegalArgumentException(
                    "Card number must contain 12 to 19 digits."
            );
        }

        this.maskedReference =
                "****" + cardNumber.substring(cardNumber.length() - 4);
    }

    /**
     * Returns the payment method name.
     *
     * @return Credit Card
     */
    @Override
    public String getMethodName() {
        return "Credit Card";
    }

    /**
     * Charges the credit card.
     *
     * @param amount payment amount, rounded to two decimal places before charging
     * @param customerName name of the paying customer
     * @return receipt for the completed payment
     * @throws IllegalArgumentException if the amount or customer name is invalid
     */
    @Override
    public PaymentReceipt pay(double amount, String customerName) {
        double chargedAmount = PaymentValidation.requireAmount(amount);
        PaymentValidation.requireCustomerName(customerName);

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
                "CreditCardPayment",
                "Credit card payment completed for " + customerName
                        + ", amount=" + chargedAmount
                        + ", reference=" + maskedReference
        );

        return receipt;
    }
}
