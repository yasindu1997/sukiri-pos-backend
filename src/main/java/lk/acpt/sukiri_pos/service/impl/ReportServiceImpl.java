package lk.acpt.sukiri_pos.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.response.LowStockReportResponse;
import lk.acpt.sukiri_pos.dto.response.PurchaseReportResponse;
import lk.acpt.sukiri_pos.dto.response.SalesReportResponse;
import lk.acpt.sukiri_pos.dto.response.StockValuationResponse;
import lk.acpt.sukiri_pos.dto.response.WastageReportResponse;
import lk.acpt.sukiri_pos.entity.Ingredient;
import lk.acpt.sukiri_pos.entity.ItemSize;
import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.Purchase;
import lk.acpt.sukiri_pos.entity.PurchaseLine;
import lk.acpt.sukiri_pos.entity.WastageRecord;
import lk.acpt.sukiri_pos.entity.enums.OrderType;
import lk.acpt.sukiri_pos.entity.enums.PaymentMethod;
import lk.acpt.sukiri_pos.entity.enums.StockStatus;
import lk.acpt.sukiri_pos.entity.enums.WastageReason;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.mapper.StockMapper;
import lk.acpt.sukiri_pos.repository.IngredientRepository;
import lk.acpt.sukiri_pos.repository.ItemSizeRepository;
import lk.acpt.sukiri_pos.repository.OrderRepository;
import lk.acpt.sukiri_pos.repository.PurchaseLineRepository;
import lk.acpt.sukiri_pos.repository.PurchaseRepository;
import lk.acpt.sukiri_pos.repository.WastageRecordRepository;
import lk.acpt.sukiri_pos.security.SecurityUtils;
import lk.acpt.sukiri_pos.service.ReportService;
import lk.acpt.sukiri_pos.util.DateRangeUtils;
import lk.acpt.sukiri_pos.util.DateRangeUtils.Period;
import lk.acpt.sukiri_pos.util.DateRangeUtils.Range;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lk.acpt.sukiri_pos.util.RecipeCalculator;
import lk.acpt.sukiri_pos.util.SalesAggregator;
import lk.acpt.sukiri_pos.util.SalesAggregator.LineFigures;
import lk.acpt.sukiri_pos.util.SalesAggregator.Totals;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final OrderRepository orderRepository;
    private final WastageRecordRepository wastageRepository;
    private final IngredientRepository ingredientRepository;
    private final ItemSizeRepository itemSizeRepository;
    private final PurchaseRepository purchaseRepository;
    private final PurchaseLineRepository purchaseLineRepository;
    private final StockMapper stockMapper;

    // =====================================================================
    // Revenue & profit (spec §3.10.2)
    // =====================================================================

    @Override
    @Transactional(readOnly = true)
    public SalesReportResponse salesReport(Period period, LocalDate date) {
        Range range = DateRangeUtils.rangeOf(period, date);
        List<Order> orders = orderRepository.findPaidBetween(range.start(), range.endExclusive());
        Totals totals = SalesAggregator.totals(orders);
        List<LineFigures> lines = SalesAggregator.lines(orders);
        BigDecimal wastage = MoneyUtils.scale(wastageRepository.sumCostBetween(range.start(), range.endExclusive()));

        SalesReportResponse.Summary summary = new SalesReportResponse.Summary(
                totals.orders(), totals.grossSales(), totals.discounts(), totals.netSales(), totals.cogs(),
                totals.grossProfit(), totals.marginPercent(), wastage,
                MoneyUtils.scale(totals.grossProfit().subtract(wastage)),
                totals.serviceCharge(), totals.vat(), totals.deliveryFees(), totals.totalCollected(),
                totals.avgOrderValue());

        Range prev = DateRangeUtils.previous(period, range);
        Totals prevTotals = SalesAggregator.totals(orderRepository.findPaidBetween(prev.start(), prev.endExclusive()));
        SalesReportResponse.Comparison comparison = new SalesReportResponse.Comparison(
                DateRangeUtils.label(period, prev), prevTotals.netSales(), prevTotals.grossProfit(),
                MoneyUtils.scale(totals.netSales().subtract(prevTotals.netSales())),
                changePercent(totals.netSales(), prevTotals.netSales()),
                MoneyUtils.scale(totals.grossProfit().subtract(prevTotals.grossProfit())),
                changePercent(totals.grossProfit(), prevTotals.grossProfit()));

        List<Order> cancelled = orderRepository.findCancelledBetween(range.start(), range.endExclusive());
        List<SalesReportResponse.CancelledRow> cancelledRows = cancelled.stream()
                .map(o -> new SalesReportResponse.CancelledRow(o.getOrderNo(), o.getStatus().name(), o.getGrandTotal(),
                        o.getCancelReason(),
                        o.getCancelApprovedBy() == null ? null : o.getCancelApprovedBy().getFullName(),
                        o.getCancelledAt()))
                .toList();

        return new SalesReportResponse(period.name(), range.firstDay(), range.lastDay(),
                DateRangeUtils.label(period, range), summary, comparison,
                breakdown(period, range, orders), byOrderType(orders), byPaymentMethod(orders),
                itemRows(lines), categoryRows(lines), cashierRows(orders),
                cancelled.size(),
                MoneyUtils.scale(cancelled.stream().map(Order::getGrandTotal).reduce(BigDecimal.ZERO, BigDecimal::add)),
                cancelledRows);
    }

    @Override
    @Transactional(readOnly = true)
    public String salesReportCsv(Period period, LocalDate date) {
        SalesReportResponse r = salesReport(period, date);
        StringBuilder csv = new StringBuilder();
        csv.append(cells("Sukiri Hotel – Sales report", r.label())).append(cells("From", r.from().toString(), "To",
                r.to().toString())).append('\n');

        SalesReportResponse.Summary s = r.summary();
        csv.append(cells("Summary", "Value")).append(cells("Paid orders", String.valueOf(s.paidOrders())))
                .append(cells("Gross sales (Rs.)", plain(s.grossSales())))
                .append(cells("Discounts (Rs.)", plain(s.discounts())))
                .append(cells("Net sales (Rs.)", plain(s.netSales())))
                .append(cells("COGS (Rs.)", plain(s.cogs())))
                .append(cells("Gross profit (Rs.)", plain(s.grossProfit())))
                .append(cells("Profit margin (%)", plain(s.marginPercent())))
                .append(cells("Wastage cost (Rs.)", plain(s.wastageCost())))
                .append(cells("Profit after wastage (Rs.)", plain(s.profitAfterWastage())))
                .append(cells("Service charge (Rs.)", plain(s.serviceCharge())))
                .append(cells("VAT (Rs.)", plain(s.vat())))
                .append(cells("Delivery fees (Rs.)", plain(s.deliveryFees())))
                .append(cells("Total collected (Rs.)", plain(s.totalCollected())))
                .append(cells("Average order value (Rs.)", plain(s.avgOrderValue()))).append('\n');

        csv.append(cells("Period", "Orders", "Net sales (Rs.)", "COGS (Rs.)", "Gross profit (Rs.)", "Margin (%)"));
        r.breakdown().forEach(b -> csv.append(cells(b.label(), String.valueOf(b.orders()), plain(b.netSales()),
                plain(b.cogs()), plain(b.grossProfit()), plain(b.marginPercent()))));
        csv.append('\n');

        csv.append(cells("Item", "Size", "Category", "Qty", "Net sales (Rs.)", "COGS (Rs.)", "Gross profit (Rs.)",
                "Margin (%)"));
        r.items().forEach(i -> csv.append(cells(i.itemName(), i.sizeName(), i.categoryName(),
                String.valueOf(i.quantity()), plain(i.netSales()), plain(i.cogs()), plain(i.grossProfit()),
                plain(i.marginPercent()))));
        return csv.toString();
    }

    private List<SalesReportResponse.Bucket> breakdown(Period period, Range range, List<Order> orders) {
        Map<String, List<Order>> buckets = new LinkedHashMap<>();
        Function<Order, String> keyOf;
        if (period == Period.DAILY) {
            for (int h = 0; h < 24; h++) {
                buckets.put(String.format("%02d:00", h), new ArrayList<>());
            }
            keyOf = o -> String.format("%02d:00", o.getPaidAt().getHour());
        } else {
            DateTimeFormatter fmt = period == Period.WEEKLY
                    ? DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)
                    : DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
            for (LocalDate d = range.firstDay(); !d.isAfter(range.lastDay()); d = d.plusDays(1)) {
                buckets.put(d.format(fmt), new ArrayList<>());
            }
            keyOf = o -> o.getPaidAt().toLocalDate().format(fmt);
        }
        orders.forEach(o -> buckets.computeIfAbsent(keyOf.apply(o), k -> new ArrayList<>()).add(o));
        return buckets.entrySet().stream().map(e -> {
            Totals t = SalesAggregator.totals(e.getValue());
            return new SalesReportResponse.Bucket(e.getKey(), t.orders(), t.netSales(), t.cogs(), t.grossProfit(),
                    t.marginPercent());
        }).toList();
    }

    private List<SalesReportResponse.Split> byOrderType(List<Order> orders) {
        Map<OrderType, List<Order>> map = new EnumMap<>(OrderType.class);
        for (OrderType t : OrderType.values()) {
            map.put(t, new ArrayList<>());
        }
        orders.forEach(o -> map.get(o.getOrderType()).add(o));
        return map.entrySet().stream().map(e -> split(e.getKey().name(), e.getValue())).toList();
    }

    private List<SalesReportResponse.Split> byPaymentMethod(List<Order> orders) {
        Map<PaymentMethod, List<Order>> map = new EnumMap<>(PaymentMethod.class);
        for (PaymentMethod m : PaymentMethod.values()) {
            map.put(m, new ArrayList<>());
        }
        orders.stream().filter(o -> o.getPayment() != null).forEach(o -> map.get(o.getPayment().getMethod()).add(o));
        return map.entrySet().stream().map(e -> split(e.getKey().name(), e.getValue())).toList();
    }

    private static SalesReportResponse.Split split(String key, List<Order> orders) {
        Totals t = SalesAggregator.totals(orders);
        return new SalesReportResponse.Split(key, t.orders(), t.netSales(), t.totalCollected());
    }

    private List<SalesReportResponse.ItemRow> itemRows(List<LineFigures> lines) {
        record Key(String item, String size, String category) {
        }
        Map<Key, List<LineFigures>> grouped = lines.stream().collect(Collectors.groupingBy(
                l -> new Key(l.line().getItemNameSnapshot(), l.line().getSizeNameSnapshot(),
                        l.line().getCategoryNameSnapshot()),
                LinkedHashMap::new, Collectors.toList()));
        return grouped.entrySet().stream().map(e -> {
            long qty = e.getValue().stream().mapToLong(l -> l.line().getQuantity()).sum();
            BigDecimal net = sum(e.getValue(), LineFigures::netSales);
            BigDecimal cogs = sum(e.getValue(), LineFigures::cogs);
            BigDecimal profit = MoneyUtils.scale(net.subtract(cogs));
            return new SalesReportResponse.ItemRow(e.getKey().item(), e.getKey().size(), e.getKey().category(), qty,
                    net, cogs, profit, MoneyUtils.percentage(profit, net));
        }).sorted(Comparator.comparing(SalesReportResponse.ItemRow::netSales).reversed()).toList();
    }

    private List<SalesReportResponse.CategoryRow> categoryRows(List<LineFigures> lines) {
        Map<String, List<LineFigures>> grouped = lines.stream().collect(Collectors.groupingBy(
                l -> l.line().getCategoryNameSnapshot(), LinkedHashMap::new, Collectors.toList()));
        return grouped.entrySet().stream().map(e -> {
            long qty = e.getValue().stream().mapToLong(l -> l.line().getQuantity()).sum();
            BigDecimal net = sum(e.getValue(), LineFigures::netSales);
            BigDecimal cogs = sum(e.getValue(), LineFigures::cogs);
            BigDecimal profit = MoneyUtils.scale(net.subtract(cogs));
            return new SalesReportResponse.CategoryRow(e.getKey(), qty, net, cogs, profit,
                    MoneyUtils.percentage(profit, net));
        }).sorted(Comparator.comparing(SalesReportResponse.CategoryRow::netSales).reversed()).toList();
    }

    private List<SalesReportResponse.CashierRow> cashierRows(List<Order> orders) {
        Map<String, List<Order>> grouped = orders.stream().collect(Collectors.groupingBy(
                o -> o.getCreatedBy().getFullName(), LinkedHashMap::new, Collectors.toList()));
        return grouped.entrySet().stream().map(e -> {
            Totals t = SalesAggregator.totals(e.getValue());
            return new SalesReportResponse.CashierRow(e.getKey(), t.orders(), t.netSales(), t.discounts());
        }).sorted(Comparator.comparing(SalesReportResponse.CashierRow::netSales).reversed()).toList();
    }

    // =====================================================================
    // Stock reports (spec §3.10.3, §3.10.4)
    // =====================================================================

    @Override
    @Transactional(readOnly = true)
    public LowStockReportResponse lowStock() {
        boolean admin = SecurityUtils.isAdmin();
        Map<Long, PurchaseLine> lastPurchase = purchaseLineRepository.findLatestPerIngredient().stream()
                .collect(Collectors.toMap(pl -> pl.getIngredient().getId(), Function.identity(), (a, b) -> a));

        List<Ingredient> low = ingredientRepository.findByActiveTrueOrderByNameAsc().stream()
                .filter(i -> i.getStatus() != StockStatus.OK)
                .sorted(Comparator.comparing((Ingredient i) -> i.getStatus() == StockStatus.OUT ? 0 : 1)
                        .thenComparing(i -> i.getReorderLevel().subtract(i.getStockQty()), Comparator.reverseOrder()))
                .toList();

        BigDecimal totalReorder = BigDecimal.ZERO;
        List<LowStockReportResponse.Row> rows = new ArrayList<>();
        for (Ingredient i : low) {
            BigDecimal shortfall = MoneyUtils.scaleQty(i.getReorderLevel().subtract(i.getStockQty()).max(BigDecimal.ZERO));
            BigDecimal reorderCost = MoneyUtils.scale(shortfall.multiply(i.getAvgCost()));
            totalReorder = totalReorder.add(reorderCost);
            PurchaseLine pl = lastPurchase.get(i.getId());
            rows.add(new LowStockReportResponse.Row(i.getId(), i.getName(), i.getUnit(), i.getStockQty(),
                    i.getReorderLevel(), shortfall,
                    admin ? i.getAvgCost() : null, admin ? reorderCost : null, i.getStatus(),
                    pl == null ? null : pl.getPurchase().getPurchaseDate(),
                    pl == null ? null : pl.getPurchase().getSupplier().getName()));
        }

        List<LowStockReportResponse.BlockedSize> blocked = new ArrayList<>();
        for (ItemSize size : itemSizeRepository.findAllSellable()) {
            RecipeCalculator.firstShortIngredient(size).ifPresent(ing -> blocked.add(
                    new LowStockReportResponse.BlockedSize(size.getItem().getId(), size.getItem().getName(),
                            size.getName(), size.getItem().getCategory().getName(), ing.getName())));
        }
        blocked.sort(Comparator.comparing(LowStockReportResponse.BlockedSize::itemName)
                .thenComparing(LowStockReportResponse.BlockedSize::sizeName));

        long out = low.stream().filter(i -> i.getStatus() == StockStatus.OUT).count();
        return new LowStockReportResponse(out, low.size() - out, admin ? MoneyUtils.scale(totalReorder) : null, rows,
                blocked);
    }

    @Override
    @Transactional(readOnly = true)
    public StockValuationResponse stockValuation() {
        List<StockValuationResponse.Row> rows = ingredientRepository.findAllByOrderByNameAsc().stream()
                .map(i -> new StockValuationResponse.Row(i.getId(), i.getName(), i.getUnit(), i.getStockQty(),
                        i.getAvgCost(), MoneyUtils.scale(i.getStockQty().max(BigDecimal.ZERO).multiply(i.getAvgCost())),
                        i.getStatus()))
                .toList();
        BigDecimal total = rows.stream().map(StockValuationResponse.Row::value).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new StockValuationResponse(MoneyUtils.scale(total), rows);
    }

    @Override
    @Transactional(readOnly = true)
    public WastageReportResponse wastage(LocalDate from, LocalDate to) {
        LocalDate[] r = defaultRange(from, to);
        List<WastageRecord> records = wastageRepository.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
                r[0].atStartOfDay(), r[1].plusDays(1).atStartOfDay());
        Map<WastageReason, List<WastageRecord>> byReason = records.stream()
                .collect(Collectors.groupingBy(WastageRecord::getReason, () -> new EnumMap<>(WastageReason.class),
                        Collectors.toList()));
        List<WastageReportResponse.ReasonTotal> totals = byReason.entrySet().stream()
                .map(e -> new WastageReportResponse.ReasonTotal(e.getKey().name(), e.getValue().size(),
                        MoneyUtils.scale(e.getValue().stream().map(WastageRecord::getTotalCost)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))))
                .toList();
        BigDecimal total = records.stream().map(WastageRecord::getTotalCost).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new WastageReportResponse(r[0], r[1], MoneyUtils.scale(total), totals,
                records.stream().map(stockMapper::toResponse).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseReportResponse purchases(LocalDate from, LocalDate to) {
        LocalDate[] r = defaultRange(from, to);
        List<Purchase> purchases = purchaseRepository.findWithLinesBetween(r[0], r[1]);

        Map<String, List<Purchase>> bySupplier = purchases.stream().collect(Collectors.groupingBy(
                p -> p.getSupplier().getName(), LinkedHashMap::new, Collectors.toList()));
        List<PurchaseReportResponse.SupplierTotal> supplierTotals = bySupplier.entrySet().stream()
                .map(e -> new PurchaseReportResponse.SupplierTotal(e.getKey(), e.getValue().size(),
                        MoneyUtils.scale(e.getValue().stream().map(Purchase::getTotalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))))
                .sorted(Comparator.comparing(PurchaseReportResponse.SupplierTotal::total).reversed())
                .toList();

        Map<Ingredient, List<PurchaseLine>> byIngredient = purchases.stream().flatMap(p -> p.getLines().stream())
                .collect(Collectors.groupingBy(PurchaseLine::getIngredient, LinkedHashMap::new, Collectors.toList()));
        List<PurchaseReportResponse.IngredientTotal> ingredientTotals = byIngredient.entrySet().stream()
                .map(e -> {
                    BigDecimal qty = e.getValue().stream().map(PurchaseLine::getQuantity)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal total = e.getValue().stream().map(PurchaseLine::getLineTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new PurchaseReportResponse.IngredientTotal(e.getKey().getName(), e.getKey().getUnit(),
                            MoneyUtils.scaleQty(qty), MoneyUtils.scale(total),
                            qty.signum() == 0 ? null : total.divide(qty, 4, RoundingMode.HALF_UP));
                })
                .sorted(Comparator.comparing(PurchaseReportResponse.IngredientTotal::total).reversed())
                .toList();

        BigDecimal spend = purchases.stream().map(Purchase::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PurchaseReportResponse(r[0], r[1], purchases.size(), MoneyUtils.scale(spend), supplierTotals,
                ingredientTotals);
    }

    // =====================================================================
    // helpers
    // =====================================================================

    private static LocalDate[] defaultRange(LocalDate from, LocalDate to) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.withDayOfMonth(1) : from;
        if (start.isAfter(end)) {
            throw BusinessValidationException.field("from", "'From' date must be on or before 'To' date");
        }
        return new LocalDate[] { start, end };
    }

    private static BigDecimal changePercent(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) {
            return null;
        }
        return current.subtract(previous).multiply(MoneyUtils.HUNDRED).divide(previous.abs(), 2, RoundingMode.HALF_UP);
    }

    private static <T> BigDecimal sum(List<T> list, Function<T, BigDecimal> f) {
        return MoneyUtils.scale(list.stream().map(f).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private static String plain(BigDecimal v) {
        return v == null ? "" : v.toPlainString();
    }

    /** One CSV row with RFC 4180 quoting. */
    private static String cells(String... values) {
        return java.util.Arrays.stream(values)
                .map(v -> v == null ? "" : v)
                .map(v -> v.contains(",") || v.contains("\"") || v.contains("\n")
                        ? "\"" + v.replace("\"", "\"\"") + "\"" : v)
                .collect(Collectors.joining(",")) + "\n";
    }
}
