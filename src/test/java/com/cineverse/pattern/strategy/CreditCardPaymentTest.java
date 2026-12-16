
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreditCardPaymentTest {

    @Test
    void shouldReturnReceiptAfterSuccessfulPayment() {
        CreditCardPayment payment =
                new CreditCardPayment("1234567890123456");

        PaymentReceipt receipt = payment.pay(250.0, "Habiba");

        assertNotNull(receipt);
        assertEquals("Credit Card", receipt.getMethod());
        assertEquals(250.0, receipt.getAmount());
        assertEquals("SUCCESS", receipt.getStatus());
        assertEquals("****3456", receipt.getMaskedReference());
        assertNotNull(receipt.getTransactionId());
        assertNotNull(receipt.getTimestamp());
    }

    @Test
    void shouldRejectInvalidCardNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CreditCardPayment("1234")
        );
    }

    @Test
    void shouldRejectNullCardNumber() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CreditCardPayment(null)
        );
    }

    @Test
    void shouldRejectInvalidPaymentAmount() {
        CreditCardPayment payment =
                new CreditCardPayment("1234567890123456");

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.pay(-100.0, "Habiba")
        );
    }

    @Test
    void shouldRejectInvalidCustomerName() {
        CreditCardPayment payment =
                new CreditCardPayment("1234567890123456");

        assertThrows(
                IllegalArgumentException.class,
                () -> payment.pay(100.0, " ")
        );
    }
}
