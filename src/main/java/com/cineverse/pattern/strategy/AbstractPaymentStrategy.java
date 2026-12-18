package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.util.Money;
import com.cineverse.util.PatternTraceLogger;
import com.cineverse.util.Validate;

import java.time.Instant;
import java.util.UUID;

/**
 * The steps every payment method shares: check the input, charge, trace and create the receipt.
 * A concrete method supplies the format of its reference and may override {@link #charge(double)}.
 */
// [Pattern: Strategy - AbstractStrategy] Shared base of the payment strategies.
public abstract class AbstractPaymentStrategy implements PaymentStrategy {

    private static final int VISIBLE_DIGITS = 4;

    private final String methodName;
    private final String maskedReference;

    /**
     * Creates the shared part of a payment method. The full reference is never stored.
     *
     * @param methodName    name shown to the user
     * @param reference     card number, phone number or code to charge
     * @param allowedFormat regular expression the whole reference must match
     * @param formatError   error message when it does not match
     * @throws IllegalArgumentException if the reference does not match the format
     */
    protected AbstractPaymentStrategy(
            String methodName, String reference, String allowedFormat, String formatError) {
        if (reference == null || !reference.matches(allowedFormat)) {
            throw new IllegalArgumentException(formatError);
        }
        this.methodName = methodName;
        this.maskedReference = "****" + reference.substring(reference.length() - VISIBLE_DIGITS);
    }

    /**
     * Takes the money. Does nothing by default, because this project has no real payment provider.
     *
     * @param amount positive amount, already rounded to two decimal places
     * @throws IllegalArgumentException if the amount cannot be charged
     */
    protected void charge(double amount) {
    }

    /** {@inheritDoc} */
    @Override
    public final PaymentReceipt pay(double amount, String customerName) {
        double roundedAmount = Money.round(Validate.requireNonNegative(amount, "Payment amount"));
        if (roundedAmount == 0) {
            throw new IllegalArgumentException("Payment amount must be at least 0.01");
        }
        String customer = Validate.requireText(customerName, "Customer name");

        charge(roundedAmount);

        PatternTraceLogger.getInstance().record("Strategy", getClass().getSimpleName(),
                methodName + " payment completed for " + customer
                        + ", amount=" + roundedAmount
                        + ", reference=" + maskedReference);
        return new PaymentReceipt(UUID.randomUUID().toString(), methodName, roundedAmount,
                maskedReference, Instant.now(), "SUCCESS");
    }

    /** {@inheritDoc} */
    @Override
    public String getMethodName() {
        return methodName;
    }
}
