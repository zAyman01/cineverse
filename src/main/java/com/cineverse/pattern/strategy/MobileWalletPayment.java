
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.util.PatternTraceLogger;

import java.time.Instant;
import java.util.UUID;

/**
 * Processes payments using a mobile wallet.
 */
// [Pattern: Strategy - ConcreteStrategy]
public class MobileWalletPayment implements PaymentStrategy {

    private final String maskedReference;

    /**
     * Creates a mobile wallet payment strategy.
     *
     * @param walletReference wallet phone number or ID containing 8 to 15 digits, optionally starting with +
     * @throws IllegalArgumentException if the wallet reference is invalid
     */
    public MobileWalletPayment(String walletReference) {
        if (walletReference == null
                || !walletReference.matches("\\+?\\d{8,15}")) {
            throw new IllegalArgumentException(
                    "Wallet reference must contain 8 to 15 digits, "
                            + "optionally starting with +."
            );
        }

        String digitsOnly = walletReference.replace("+", "");

        this.maskedReference =
                "****" + digitsOnly.substring(digitsOnly.length() - 4);
    }

    /**
     * Returns the payment method name.
     *
     * @return Mobile Wallet
     */
    @Override
    public String getMethodName() {
        return "Mobile Wallet";
    }

    /**
     * Charges the mobile wallet.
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
                "MobileWalletPayment",
                "Mobile wallet payment completed for " + customerName
                        + ", amount=" + chargedAmount
                        + ", reference=" + maskedReference
        );

        return receipt;
    }
}
