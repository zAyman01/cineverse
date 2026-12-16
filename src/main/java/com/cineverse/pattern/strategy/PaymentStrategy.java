
package com.cineverse.pattern.strategy;

import com.cineverse.model.PaymentReceipt;


public interface PaymentStrategy {

    /**
     * Returns the display name of this payment method.
     *
     * @return payment method name
     */
    String getMethodName();


    PaymentReceipt pay(double amount, String customerName);
}
