package com.cineverse.pattern.strategy;

import com.cineverse.util.Money;
import com.cineverse.util.Validate;

/**
 * Pays with a gift card, as long as its balance lasts.
 */
// [Pattern: Strategy - ConcreteStrategy] Deducts each payment from the card balance.
public class GiftCardPayment extends AbstractPaymentStrategy {

    private double balance;

    /**
     * Creates the payment method.
     *
     * @param giftCardCode   code of 8 to 20 letters or digits
     * @param initialBalance money on the card
     * @throws IllegalArgumentException if the code or balance is invalid
     */
    public GiftCardPayment(String giftCardCode, double initialBalance) {
        super("Gift Card", giftCardCode, "[A-Za-z0-9]{8,20}",
                "Gift card code must contain 8 to 20 letters or digits");
        this.balance = Money.round(Validate.requireNonNegative(initialBalance, "Gift card balance"));
    }

    /** Deducts the amount. Synchronized, so two payments cannot spend the same money. */
    @Override
    protected synchronized void charge(double amount) {
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient gift card balance");
        }
        balance = Money.round(balance - amount);
    }

    /**
     * Returns the money left on the card.
     *
     * @return remaining balance in EGP
     */
    public synchronized double getBalance() {
        return balance;
    }
}
