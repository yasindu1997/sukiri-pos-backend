package lk.acpt.sukiri_pos.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.response.DashboardResponse;
import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.repository.IngredientRepository;
import lk.acpt.sukiri_pos.repository.OrderRepository;
import lk.acpt.sukiri_pos.security.SecurityUtils;
import lk.acpt.sukiri_pos.security.UserPrincipal;
import lk.acpt.sukiri_pos.service.DashboardService;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lk.acpt.sukiri_pos.util.SalesAggregator;
import lk.acpt.sukiri_pos.util.SalesAggregator.LineFigures;
import lk.acpt.sukiri_pos.util.SalesAggregator.Totals;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final OrderRepository orderRepository;
    private final IngredientRepository ingredientRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        UserPrincipal me = SecurityUtils.currentPrincipal();
        LocalDate today = LocalDate.now();

        long openOrders = orderRepository.findByStatusOrderByCreatedAtAsc(OrderStatus.OPEN).size();
        List<Ingredient> low = ingredientRepository.findByActiveTrueOrderByNameAsc().stream()
                .filter(i -> i.getStatus() != StockStatus.OK)
                .sorted(Comparator.comparing((Ingredient i) -> i.getStatus() == StockStatus.OUT ? 0 : 1)
                        .thenComparing(Ingredient::getName))
                .toList();
        List<DashboardResponse.LowStockItem> lowTop = low.stream().limit(5)
                .map(i -> new DashboardResponse.LowStockItem(i.getId(), i.getName(), i.getUnit(), i.getStockQty(),
                        i.getReorderLevel(), i.getStatus()))
                .toList();

        List<Order> paidToday = orderRepository.findPaidBetween(today.atStartOfDay(), today.plusDays(1).atStartOfDay());
        List<Order> mine = paidToday.stream()
                .filter(o -> o.getPaidBy() != null && o.getPaidBy().getId().equals(me.getId()))
                .toList();
        BigDecimal myCollected = MoneyUtils.scale(mine.stream().map(Order::getGrandTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        if (!me.isAdmin()) {
            return new DashboardResponse("CASHIER", openOrders, low.size(), lowTop, mine.size(), myCollected,
                    null, null, null, null, null, null);
        }

        Totals todayTotals = SalesAggregator.totals(paidToday);
        return new DashboardResponse("ADMIN", openOrders, low.size(), lowTop, mine.size(), myCollected,
                todayTotals.netSales(), todayTotals.grossProfit(), todayTotals.marginPercent(), todayTotals.orders(),
                topItems(paidToday), last7Days(today));
    }

    private List<DashboardResponse.TopItem> topItems(List<Order> orders) {
        record Key(String item, String size) {
        }
        Map<Key, List<LineFigures>> grouped = SalesAggregator.lines(orders).stream().collect(Collectors.groupingBy(
                l -> new Key(l.line().getItemNameSnapshot(), l.line().getSizeNameSnapshot()),
                LinkedHashMap::new, Collectors.toList()));
        return grouped.entrySet().stream()
                .map(e -> new DashboardResponse.TopItem(e.getKey().item(), e.getKey().size(),
                        e.getValue().stream().mapToLong(l -> l.line().getQuantity()).sum(),
                        MoneyUtils.scale(e.getValue().stream().map(LineFigures::netSales)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))))
                .sorted(Comparator.comparingLong(DashboardResponse.TopItem::quantity).reversed()
                        .thenComparing(DashboardResponse.TopItem::netSales, Comparator.reverseOrder()))
                .limit(5)
                .toList();
    }

    private List<DashboardResponse.DayPoint> last7Days(LocalDate today) {
        LocalDate first = today.minusDays(6);
        List<Order> orders = orderRepository.findPaidBetween(first.atStartOfDay(), today.plusDays(1).atStartOfDay());
        Map<LocalDate, List<Order>> byDay = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getPaidAt().toLocalDate()));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
        List<DashboardResponse.DayPoint> points = new ArrayList<>();
        for (LocalDate d = first; !d.isAfter(today); d = d.plusDays(1)) {
            Totals t = SalesAggregator.totals(byDay.getOrDefault(d, List.of()));
            points.add(new DashboardResponse.DayPoint(d, d.format(fmt), t.netSales(), t.grossProfit()));
        }
        return points;
    }
}
