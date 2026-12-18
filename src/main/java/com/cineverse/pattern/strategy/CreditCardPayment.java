package com.cineverse.pattern.strategy;

/**
 * Pays with a credit card.
 */
// [Pattern: Strategy - ConcreteStrategy] Accepts a card number of 12 to 19 digits.
public class CreditCardPayment extends AbstractPaymentStrategy {

    /**
     * Creates the payment method.
     *
     * @param cardNumber card number of 12 to 19 digits
     * @throws IllegalArgumentException if the card number is invalid
     */
    public CreditCardPayment(String cardNumber) {
        super("Credit Card", cardNumber, "\\d{12,19}", "Card number must contain 12 to 19 digits");
    }
}
