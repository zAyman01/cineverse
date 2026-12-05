/**
 * Interchangeable dynamic pricing and payment processing algorithms.
 *
 * <p><b>Design Pattern:</b> Strategy Pattern (Behavioral).
 *
 * <p>Upcoming classes in Phase 2:
 * <ul>
 *   <li>{@code PricingStrategy} — Strategy interface computing final showtime/seat pricing.</li>
 *   <li>{@code StandardPricingStrategy}, {@code MatineePricingStrategy}, {@code WeekendSurgePricingStrategy}, {@code StudentDiscountStrategy}, {@code LoyaltyPricingStrategy} — Concrete pricing rules.</li>
 *   <li>{@code PaymentStrategy} — Strategy interface executing checkout and returning a {@code PaymentReceipt}.</li>
 *   <li>{@code CreditCardPayment}, {@code MobileWalletPayment}, {@code GiftCardPayment} — Concrete payment methods.</li>
 * </ul>
 */
package com.cineverse.pattern.strategy;
