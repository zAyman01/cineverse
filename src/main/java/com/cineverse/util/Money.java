package com.cineverse.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The one place that decides how prices are rounded.
 */
public final class Money {

    private Money() {
    }

    /**
     * Rounds an amount half-up to two decimal places.
     *
     * @param amount finite amount in EGP
     * @return the rounded amount
     */
    public static double round(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
