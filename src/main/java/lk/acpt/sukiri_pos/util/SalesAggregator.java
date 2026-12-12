package lk.acpt.sukiri_pos.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.OrderItem;

/**
 * Report arithmetic over paid orders (spec §3.10.1). Pure functions, no database access.
 */
public final class SalesAggregator {

    private SalesAggregator() {
    }

    /** Totals for a set of paid orders. */
    public record Totals(long orders, BigDecimal grossSales, BigDecimal discounts, BigDecimal netSales,
            BigDecimal cogs, BigDecimal serviceCharge, BigDecimal vat, BigDecimal deliveryFees,
            BigDecimal totalCollected) {

        public BigDecimal grossProfit() {
            return MoneyUtils.scale(netSales.subtract(cogs));
        }

        public BigDecimal marginPercent() {
            return MoneyUtils.percentage(grossProfit(), netSales);
        }

        public BigDecimal avgOrderValue() {
            return orders == 0 ? MoneyUtils.scale(BigDecimal.ZERO)
                    : netSales.divide(BigDecimal.valueOf(orders), 2, RoundingMode.HALF_UP);
        }
    }

    /**
     * One sold line with its share of the order discount, so that the item-level net sales
     * add up exactly to the report's net sales (spec FR-10.6).
     */
    public record LineFigures(Order order, OrderItem line, BigDecimal netSales, BigDecimal cogs) {

        public BigDecimal grossProfit() {
            return MoneyUtils.scale(netSales.subtract(cogs));
        }
    }

    public static Totals totals(Collection<Order> orders) {
        BigDecimal gross = BigDecimal.ZERO, discounts = BigDecimal.ZERO, net = BigDecimal.ZERO, cogs = BigDecimal.ZERO,
                service = BigDecimal.ZERO, vat = BigDecimal.ZERO, delivery = BigDecimal.ZERO, collected = BigDecimal.ZERO;
        for (Order o : orders) {
            for (OrderItem line : o.activeItems()) {
                gross = gross.add(line.getLineGross());
                discounts = discounts.add(line.getDiscountAmount());
                cogs = cogs.add(lineCost(line));
            }
            discounts = discounts.add(o.getOrderDiscountAmount());
            net = net.add(o.getNetSales());
            service = service.add(o.getServiceChargeAmount());
            vat = vat.add(o.getVatAmount());
            collected = collected.add(o.getGrandTotal());
            // Exactly what the bill charged for delivery.
            delivery = delivery.add(o.getGrandTotal().subtract(o.getNetSales())
                    .subtract(o.getServiceChargeAmount()).subtract(o.getVatAmount()));
        }
        return new Totals(orders.size(), MoneyUtils.scale(gross), MoneyUtils.scale(discounts), MoneyUtils.scale(net),
                MoneyUtils.scale(cogs), MoneyUtils.scale(service), MoneyUtils.scale(vat), MoneyUtils.scale(delivery),
                MoneyUtils.scale(collected));
    }

    public static List<LineFigures> lines(Collection<Order> orders) {
        List<LineFigures> result = new ArrayList<>();
        for (Order o : orders) {
            List<OrderItem> active = o.activeItems();
            BigDecimal orderDiscount = o.getOrderDiscountAmount();
            BigDecimal subtotal = o.getItemsSubtotal();
            BigDecimal allocated = BigDecimal.ZERO;
            for (int i = 0; i < active.size(); i++) {
                OrderItem line = active.get(i);
                BigDecimal share;
                if (orderDiscount.signum() == 0 || subtotal.signum() == 0) {
                    share = BigDecimal.ZERO;
                } else if (i == active.size() - 1) {
                    share = orderDiscount.subtract(allocated); // remainder: totals stay exact
                } else {
                    share = MoneyUtils.scale(orderDiscount.multiply(line.getLineNet())
                            .divide(subtotal, 10, RoundingMode.HALF_UP));
                    allocated = allocated.add(share);
                }
                result.add(new LineFigures(o, line, MoneyUtils.scale(line.getLineNet().subtract(share)),
                        lineCost(line)));
            }
        }
        return result;
    }

    public static BigDecimal lineCost(OrderItem line) {
        return line.getUnitCost() == null ? MoneyUtils.scale(BigDecimal.ZERO)
                : MoneyUtils.scale(line.getUnitCost().multiply(BigDecimal.valueOf(line.getQuantity())));
    }
}
