package com.cineverse.pattern.decorator;

import com.cineverse.util.Validate;

import java.util.Locale;
import java.util.function.UnaryOperator;

/**
 * Every add-on a customer can choose, with the key used by the REST API and the decorator that
 * adds it to a ticket.
 */
public enum AddOn {

    /** Popcorn combo. */
    POPCORN("popcorn", PopcornAddon::new),
    /** 3D viewing. */
    THREE_D("3d", ThreeDAddon::new),
    /** VIP lounge access. */
    VIP("vip", VipAddon::new),
    /** Premium seat upgrade. */
    PREMIUM_SEAT("premium-seat", PremiumSeatAddon::new),
    /** Snack box. */
    SNACK("snack", SnackAddon::new);

    private final String key;
    private final UnaryOperator<TicketComponent> decorator;

    AddOn(String key, UnaryOperator<TicketComponent> decorator) {
        this.key = key;
        this.decorator = decorator;
    }

    /**
     * Finds an add-on by its key, ignoring case.
     *
     * @param key add-on key, for example {@code "premium-seat"}
     * @return the matching add-on
     * @throws IllegalArgumentException if the key is blank or unknown
     */
    public static AddOn fromKey(String key) {
        String wanted = Validate.requireText(key, "Add-on").toLowerCase(Locale.ROOT);
        for (AddOn addOn : values()) {
            if (addOn.key.equals(wanted)) {
                return addOn;
            }
        }
        throw new IllegalArgumentException("Unsupported add-on: " + key);
    }

    /**
     * Wraps a ticket in the decorator of this add-on.
     *
     * @param ticket ticket to extend
     * @return the ticket with the add-on
     */
    public TicketComponent addTo(TicketComponent ticket) {
        return decorator.apply(ticket);
    }

    /**
     * Returns the key used by the REST API.
     *
     * @return key such as {@code "premium-seat"}
     */
    public String getKey() {
        return key;
    }
}
