package lk.acpt.sukiri_pos.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.OrderItem;
import lk.acpt.sukiri_pos.entity.enums.DiscountType;
import lk.acpt.sukiri_pos.entity.enums.OrderType;
import lk.acpt.sukiri_pos.service.impl.PricingServiceImpl;

class SalesAggregatorTest {

    private final PricingServiceImpl pricing = new PricingServiceImpl();

    @Test
    void totalsMatchDefinitions() {
        Order o = specExample();

        SalesAggregator.Totals t = SalesAggregator.totals(List.of(o));

        assertThat(t.grossSales()).isEqualByComparingTo("3850.00");
        assertThat(t.discounts()).isEqualByComparingTo("350.00"); // 240 line + 110 order
        assertThat(t.netSales()).isEqualByComparingTo("3500.00");
        assertThat(t.cogs()).isEqualByComparingTo("1200.00");
        assertThat(t.grossProfit()).isEqualByComparingTo("2300.00");
        assertThat(t.marginPercent()).isEqualByComparingTo("65.71");
        assertThat(t.serviceCharge()).isEqualByComparingTo("350.00");
        assertThat(t.vat()).isEqualByComparingTo("693.00");
        assertThat(t.deliveryFees()).isEqualByComparingTo("0");
        assertThat(t.totalCollected()).isEqualByComparingTo("4543.00");
    }

    @Test
    void orderDiscountIsAllocatedSoItemNetSalesAddUp() {
        Order o = specExample();

        List<SalesAggregator.LineFigures> lines = SalesAggregator.lines(List.of(o));

        BigDecimal sum = lines.stream().map(SalesAggregator.LineFigures::netSales)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(sum).isEqualByComparingTo("3500.00");
    }

    @Test
    void marginIsNullWhenNoSales() {
        assertThat(SalesAggregator.totals(List.of()).marginPercent()).isNull();
    }

    /** Spec §3.8.2 order, with unit costs 300 / 400 / 100 → COGS 600 + 400 + 200 = 1,200. */
    private Order specExample() {
        Order order = new Order();
        order.setOrderType(OrderType.DINE_IN);
        order.setServiceChargePercent(new BigDecimal("10"));
        order.setVatPercent(new BigDecimal("18"));
        OrderItem kottu = line(order, "1200.00", 2, "300.00");
        kottu.setDiscountType(DiscountType.PERCENT);
        kottu.setDiscountValue(new BigDecimal("10"));
        line(order, "950.00", 1, "400.00");
        line(order, "250.00", 2, "100.00");
        order.setOrderDiscountType(DiscountType.AMOUNT);
        order.setOrderDiscountValue(new BigDecimal("110"));
        pricing.recalculate(order);
        return order;
    }

    private static OrderItem line(Order order, String price, int qty, String cost) {
        OrderItem item = new OrderItem();
        item.setUnitPrice(new BigDecimal(price));
        item.setUnitCost(new BigDecimal(cost));
        item.setQuantity(qty);
        order.addItem(item);
        return item;
    }
}
