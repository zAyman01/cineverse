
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
        assertEquals("Mobile Wallet", receipt.method());
        assertEquals(100.0, receipt.amount());
        assertEquals("SUCCESS", receipt.status());
        assertEquals("****5678", receipt.maskedReference());
        assertNotNull(receipt.transactionId());
        assertNotNull(receipt.timestamp());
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
