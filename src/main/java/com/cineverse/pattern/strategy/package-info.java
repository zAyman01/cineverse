/**
 * Interchangeable dynamic pricing and payment processing algorithms.
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (Behavioral).
 *
 * <p>Classes:
 * <ul>
 *   <li>{@code PricingStrategy} — Strategy interface computing final showtime/seat pricing.</li>
 *   <li>{@code AbstractPricingStrategy} — Validation, rounding and tracing shared by all pricing rules.</li>
 *   <li>{@code StandardPricingStrategy}, {@code MatineePricingStrategy},
 *       {@code WeekendSurgePricingStrategy}, {@code StudentDiscountStrategy}, {@code LoyaltyPricingStrategy} —
 *       Concrete pricing rules.</li>
 *   <li>{@code PaymentStrategy} — Strategy interface executing checkout and returning a
 *       {@code PaymentReceipt}.</li>
 *   <li>{@code AbstractPaymentStrategy} — Validation, masking and receipts shared by all payment
 *       methods.</li>
 *   <li>{@code CreditCardPayment}, {@code MobileWalletPayment}, {@code GiftCardPayment} — Concrete
 *       payment methods.</li>
 * </ul>
 */
package com.cineverse.pattern.strategy;
