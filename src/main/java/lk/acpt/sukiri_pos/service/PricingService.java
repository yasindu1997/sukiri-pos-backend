package lk.acpt.sukiri_pos.service;

import lk.acpt.sukiri_pos.entity.Order;

/** The single place where bill amounts are calculated (spec §3.8.1). */
public interface PricingService {

    /**
     * Recalculates every line and order amount in place, in this order:
     * line gross → line discount → items subtotal → order discount → net sales →
     * service charge (dine-in) → delivery fee (delivery) → VAT → grand total.
     */
    void recalculate(Order order);
}
