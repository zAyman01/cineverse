
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MobileWalletPaymentTest {

    @Test
    void payShouldReturnSuccessfulReceipt() {
        MobileWalletPayment payment =
                new MobileWalletPayment("01012345678");

        PaymentReceipt receipt = payment.pay(100.0, "Habiba");

        assertNotNull(receipt);
        assertEquals("Mobile Wallet", receipt.getMethod());
        assertEquals(100.0, receipt.getAmount());
        assertEquals("SUCCESS", receipt.getStatus());
        assertEquals("****5678", receipt.getMaskedReference());
        assertNotNull(receipt.getTransactionId());
        assertNotNull(receipt.getTimestamp());
    }

    @Test
    void constructorShouldRejectInvalidPhoneNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> new MobileWalletPayment("123"));
    }

    @Test
    void payShouldRejectInvalidAmount() {
        MobileWalletPayment payment =
                new MobileWalletPayment("01012345678");

        assertThrows(IllegalArgumentException.class,
                () -> payment.pay(-50.0, "Habiba"));
    }

    @Test
    void payShouldRejectEmptyCustomerName() {
        MobileWalletPayment payment =
                new MobileWalletPayment("01012345678");

        assertThrows(IllegalArgumentException.class,
                () -> payment.pay(100.0, " "));
    }
}
