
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
        assertEquals("Credit Card", receipt.method());
        assertEquals(250.0, receipt.amount());
        assertEquals("SUCCESS", receipt.status());
        assertEquals("****3456", receipt.maskedReference());
        assertNotNull(receipt.transactionId());
        assertNotNull(receipt.timestamp());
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
