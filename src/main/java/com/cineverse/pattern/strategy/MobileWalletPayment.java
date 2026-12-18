package com.cineverse.pattern.strategy;

/**
 * Pays with a mobile wallet.
 */
// [Pattern: Strategy - ConcreteStrategy] Accepts a phone number of 8 to 15 digits.
public class MobileWalletPayment extends AbstractPaymentStrategy {

    /**
     * Creates the payment method.
     *
     * @param walletPhone phone number of 8 to 15 digits, optionally starting with {@code +}
     * @throws IllegalArgumentException if the phone number is invalid
     */
    public MobileWalletPayment(String walletPhone) {
        super("Mobile Wallet", walletPhone, "\\+?\\d{8,15}",
                "Wallet phone must contain 8 to 15 digits, optionally starting with +");
    }
}
