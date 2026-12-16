package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import com.cineverse.util.PatternTraceLogger;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the behavior every {@link PaymentStrategy} implementation shares.
 */
class PaymentStrategyTest {

    private static List<PaymentStrategy> strategies() {
        return List.of(
                new CreditCardPayment("1234567890123456"),
                new MobileWalletPayment("01012345678"),
                new GiftCardPayment("GIFT20261234", 100.0)
        );
    }

    @Test
    void payShouldRoundAmountToCents() {
        for (PaymentStrategy strategy : strategies()) {
            assertEquals(11.0, strategy.pay(10.999, "Habiba").getAmount());
            assertEquals(0.3, strategy.pay(0.1 + 0.2, "Habiba").getAmount());
        }
    }

    @Test
    void payShouldRejectAmountsThatAreNotChargeable() {
        for (PaymentStrategy strategy : strategies()) {
            for (double amount : new double[] {0.004, 0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY}) {
                assertThrows(IllegalArgumentException.class, () -> strategy.pay(amount, "Habiba"));
            }
        }
    }

    @Test
    void giftCardShouldDeductExactlyTheReceiptAmount() {
        GiftCardPayment giftCard = new GiftCardPayment("GIFT20261234", 100.0);

        PaymentReceipt receipt = giftCard.pay(10.999, "Habiba");

        assertEquals(11.0, receipt.getAmount());
        assertEquals(89.0, giftCard.getBalance());
    }

    @Test
    void payShouldRecordTraceWithoutFullReference() {
        PatternTraceLogger logger = PatternTraceLogger.getInstance();

        for (PaymentStrategy strategy : strategies()) {
            logger.clear();
            PaymentReceipt receipt = strategy.pay(25.0, "Habiba");

            PatternTraceLogger.TraceEntry entry = logger.getRecentEntries(1).get(0);
            assertEquals("Strategy", entry.pattern());
            assertEquals(strategy.getClass().getSimpleName(), entry.role());
            assertTrue(entry.message().contains("amount=25.0"));
            assertTrue(entry.message().contains(receipt.getMaskedReference()));
            assertFalse(entry.message().contains("1234567890123456"));
            assertFalse(entry.message().contains("01012345678"));
            assertFalse(entry.message().contains("GIFT20261234"));
        }
    }
}
