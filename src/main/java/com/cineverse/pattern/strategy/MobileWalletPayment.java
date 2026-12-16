
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.util.PatternTraceLogger;

import java.time.Instant;
import java.util.UUID;


public class MobileWalletPayment implements PaymentStrategy {

    private final String maskedReference;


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
                "MobileWalletPayment",
                "Mobile wallet payment completed for " + customerName
                        + ", amount=" + amount
                        + ", reference=" + maskedReference
        );

        return receipt;
    }
}
