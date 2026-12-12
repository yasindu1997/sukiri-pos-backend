package lk.acpt.sukiri_pos.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.OrderItem;
import lk.acpt.sukiri_pos.entity.enums.DiscountType;
import lk.acpt.sukiri_pos.entity.enums.OrderItemStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderType;

class PricingServiceImplTest {

    private final PricingServiceImpl pricing = new PricingServiceImpl();

    /** Spec §3.8.2 worked example must total exactly Rs. 4,543.00. */
    @Test
    void workedExampleFromSpec() {
        Order order = order(OrderType.DINE_IN, "10.00", "18.00");
        OrderItem kottu = line(order, "1200.00", 2);
        kottu.setDiscountType(DiscountType.PERCENT);
        kottu.setDiscountValue(new BigDecimal("10"));
        line(order, "950.00", 1);
        line(order, "250.00", 2);
        order.setOrderDiscountType(DiscountType.AMOUNT);
        order.setOrderDiscountValue(new BigDecimal("110.00"));

        pricing.recalculate(order);

        assertThat(kottu.getLineGross()).isEqualByComparingTo("2400.00");
        assertThat(kottu.getDiscountAmount()).isEqualByComparingTo("240.00");
        assertThat(order.getItemsSubtotal()).isEqualByComparingTo("3610.00");
        assertThat(order.getOrderDiscountAmount()).isEqualByComparingTo("110.00");
        assertThat(order.getNetSales()).isEqualByComparingTo("3500.00");
        assertThat(order.getServiceChargeAmount()).isEqualByComparingTo("350.00");
        assertThat(order.getVatAmount()).isEqualByComparingTo("693.00");
        assertThat(order.getGrandTotal()).isEqualByComparingTo("4543.00");
    }

    @Test
    void takeawayHasNoServiceCharge() {
        Order order = order(OrderType.TAKEAWAY, "10.00", "18.00");
        line(order, "1000.00", 1);

        pricing.recalculate(order);

        assertThat(order.getServiceChargeAmount()).isEqualByComparingTo("0");
        assertThat(order.getVatAmount()).isEqualByComparingTo("180.00");
        assertThat(order.getGrandTotal()).isEqualByComparingTo("1180.00");
    }

    @Test
    void deliveryFeeIsTaxedAndAdded() {
        Order order = order(OrderType.DELIVERY, "10.00", "18.00");
        order.setDeliveryFee(new BigDecimal("200.00"));
        line(order, "1000.00", 1);

        pricing.recalculate(order);

        // VAT on (1000 + 200) = 216
        assertThat(order.getVatAmount()).isEqualByComparingTo("216.00");
        assertThat(order.getGrandTotal()).isEqualByComparingTo("1416.00");
    }

    @Test
    void fixedDiscountIsCappedAndRemovedLinesAreExcluded() {
        Order order = order(OrderType.TAKEAWAY, "0", "0");
        OrderItem a = line(order, "500.00", 1);
        a.setDiscountType(DiscountType.AMOUNT);
        a.setDiscountValue(new BigDecimal("900.00"));
        OrderItem removed = line(order, "800.00", 1);
        removed.setStatus(OrderItemStatus.REMOVED);

        pricing.recalculate(order);

        assertThat(a.getDiscountAmount()).isEqualByComparingTo("500.00");
        assertThat(order.getItemsSubtotal()).isEqualByComparingTo("0");
        assertThat(order.getGrandTotal()).isEqualByComparingTo("0");
    }

    @Test
    void roundsHalfUpToTwoDecimals() {
        Order order = order(OrderType.TAKEAWAY, "0", "18.00");
        line(order, "333.33", 1); // VAT 59.9994 → 60.00

        pricing.recalculate(order);

        assertThat(order.getVatAmount()).isEqualByComparingTo("60.00");
        assertThat(order.getGrandTotal()).isEqualByComparingTo("393.33");
    }

    private static Order order(OrderType type, String servicePercent, String vatPercent) {
        Order order = new Order();
        order.setOrderType(type);
        order.setServiceChargePercent(new BigDecimal(servicePercent));
        order.setVatPercent(new BigDecimal(vatPercent));
        return order;
    }

    private static OrderItem line(Order order, String price, int qty) {
        OrderItem item = new OrderItem();
        item.setUnitPrice(new BigDecimal(price));
        item.setQuantity(qty);
        order.addItem(item);
        return item;
    }
}
