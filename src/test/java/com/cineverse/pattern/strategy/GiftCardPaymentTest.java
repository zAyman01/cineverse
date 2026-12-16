
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiftCardPaymentTest {

    @Test
    void payShouldReturnSuccessfulReceiptAndUpdateBalance() {
        GiftCardPayment payment =
                new GiftCardPayment("GIFT20261234", 500.0);

        PaymentReceipt receipt = payment.pay(150.0, "Habiba");

        assertNotNull(receipt);
        assertEquals("Gift Card", receipt.getMethod());
        assertEquals(150.0, receipt.getAmount());
        assertEquals("SUCCESS", receipt.getStatus());
        assertEquals("****1234", receipt.getMaskedReference());
        assertNotNull(receipt.getTransactionId());
        assertNotNull(receipt.getTimestamp());
        assertEquals(350.0, payment.getBalance(), 0.001);
    }

    @Test
    void constructorShouldRejectInvalidGiftCardCode() {
        assertThrows(IllegalArgumentException.class,
                () -> new GiftCardPayment("123", 500.0));
    }

    @Test
    void constructorShouldRejectNegativeBalance() {
        assertThrows(IllegalArgumentException.class,
                () -> new GiftCardPayment("GIFT20261234", -100.0));
    }

    @Test
    void payShouldRejectAmountGreaterThanBalance() {
        GiftCardPayment payment =
                new GiftCardPayment("GIFT20261234", 100.0);

        assertThrows(IllegalArgumentException.class,
                () -> payment.pay(150.0, "Habiba"));

        assertEquals(100.0, payment.getBalance(), 0.001);
    }

    @Test
    void payShouldRejectInvalidAmount() {
        GiftCardPayment payment =
                new GiftCardPayment("GIFT20261234", 500.0);

        assertThrows(IllegalArgumentException.class,
                () -> payment.pay(0.0, "Habiba"));
    }

    @Test
    void payShouldRejectEmptyCustomerName() {
        GiftCardPayment payment =
                new GiftCardPayment("GIFT20261234", 500.0);

        assertThrows(IllegalArgumentException.class,
                () -> payment.pay(100.0, " "));
    }
}
