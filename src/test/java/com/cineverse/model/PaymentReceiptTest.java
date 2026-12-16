
package com.cineverse.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PaymentReceiptTest {

    @Test
    void constructorShouldCreateValidReceipt() {
        Instant now = Instant.now();

        PaymentReceipt receipt = new PaymentReceipt(
                "TX-123",
                "Credit Card",
                250.0,
                "****1234",
                now,
                "SUCCESS"
        );

        assertEquals("TX-123", receipt.getTransactionId());
        assertEquals("Credit Card", receipt.getMethod());
        assertEquals(250.0, receipt.getAmount());
        assertEquals("****1234", receipt.getMaskedReference());
        assertEquals(now, receipt.getTimestamp());
        assertEquals("SUCCESS", receipt.getStatus());
    }

    @Test
    void constructorShouldRejectEmptyTransactionId() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentReceipt(
                        " ", "Credit Card", 250.0,
                        "****1234", Instant.now(), "SUCCESS"
                ));
    }

    @Test
    void constructorShouldRejectInvalidAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentReceipt(
                        "TX-123", "Credit Card", -10.0,
                        "****1234", Instant.now(), "SUCCESS"
                ));
    }

    @Test
    void constructorShouldRejectZeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentReceipt(
                        "TX-123", "Credit Card", 0.0,
                        "****1234", Instant.now(), "SUCCESS"
                ));
    }

    @Test
    void constructorShouldRejectNullTimestamp() {
        assertThrows(NullPointerException.class,
                () -> new PaymentReceipt(
                        "TX-123", "Credit Card", 250.0,
                        "****1234", null, "SUCCESS"
                ));
    }

    @Test
    void constructorShouldRejectEmptyMethod() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentReceipt(
                        "TX-123", " ", 250.0,
                        "****1234", Instant.now(), "SUCCESS"
                ));
    }

    @Test
    void constructorShouldRejectEmptyMaskedReference() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentReceipt(
                        "TX-123", "Credit Card", 250.0,
                        " ", Instant.now(), "SUCCESS"
                ));
    }

    @Test
    void constructorShouldRejectEmptyStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> new PaymentReceipt(
                        "TX-123", "Credit Card", 250.0,
                        "****1234", Instant.now(), " "
                ));
    }
}
