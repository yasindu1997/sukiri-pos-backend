package lk.acpt.sukiri_pos.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.OrderItem;
import lk.acpt.sukiri_pos.entity.enums.DiscountType;
import lk.acpt.sukiri_pos.entity.enums.OrderItemStatus;
import lk.acpt.sukiri_pos.entity.enums.OrderType;
import lk.acpt.sukiri_pos.service.PricingService;
import lk.acpt.sukiri_pos.util.MoneyUtils;

@Service
public class PricingServiceImpl implements PricingService {

    @Override
    public void recalculate(Order order) {
        BigDecimal itemsSubtotal = BigDecimal.ZERO;
        for (OrderItem line : order.getItems()) {
            BigDecimal gross = MoneyUtils.scale(line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
            BigDecimal discount = discountAmount(line.getDiscountType(), line.getDiscountValue(), gross);
            line.setLineGross(gross);
            line.setDiscountAmount(discount);
            line.setLineNet(MoneyUtils.scale(gross.subtract(discount)));
            if (line.getStatus() == OrderItemStatus.ACTIVE) {
                itemsSubtotal = itemsSubtotal.add(line.getLineNet());
            }
        }
        itemsSubtotal = MoneyUtils.scale(itemsSubtotal);

        BigDecimal orderDiscount = discountAmount(order.getOrderDiscountType(), order.getOrderDiscountValue(),
                itemsSubtotal);
        BigDecimal netSales = MoneyUtils.scale(itemsSubtotal.subtract(orderDiscount));

        BigDecimal serviceCharge = order.getOrderType() == OrderType.DINE_IN
                ? MoneyUtils.percentOf(netSales, order.getServiceChargePercent())
                : MoneyUtils.scale(BigDecimal.ZERO);
        BigDecimal deliveryFee = order.getOrderType() == OrderType.DELIVERY
                ? MoneyUtils.scale(order.getDeliveryFee())
                : MoneyUtils.scale(BigDecimal.ZERO);
        // An empty order has nothing to deliver or tax.
        if (netSales.signum() == 0) {
            deliveryFee = MoneyUtils.scale(BigDecimal.ZERO);
        }
        BigDecimal vat = MoneyUtils.percentOf(netSales.add(serviceCharge).add(deliveryFee), order.getVatPercent());

        order.setItemsSubtotal(itemsSubtotal);
        order.setOrderDiscountAmount(orderDiscount);
        order.setNetSales(netSales);
        order.setServiceChargeAmount(serviceCharge);
        order.setVatAmount(vat);
        order.setGrandTotal(MoneyUtils.scale(netSales.add(serviceCharge).add(deliveryFee).add(vat)));
    }

    /** % of base, or a fixed Rs. amount capped at the base (amounts never go negative, FR-7.2). */
    private static BigDecimal discountAmount(DiscountType type, BigDecimal value, BigDecimal base) {
        if (type == null || value == null || value.signum() <= 0 || base.signum() <= 0) {
            return MoneyUtils.scale(BigDecimal.ZERO);
        }
        BigDecimal amount = type == DiscountType.PERCENT
                ? MoneyUtils.percentOf(base, value.min(MoneyUtils.HUNDRED))
                : MoneyUtils.scale(value);
        return amount.min(base);
    }
}
